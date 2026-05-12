(ns nc-viewer.nc.parser
  "NetCDF/HDF5 文件解析器，提取维度、变量、属性和数据统计信息."
  (:require
    [clojure.string :as str]
    [clojure.edn :as edn])
  (:import
    [ucar.nc2.dataset NetcdfDatasets]
    [ucar.nc2 Variable Dimension Attribute]
    [ucar.ma2 DataType]
    [ucar.ma2 Array]))

(defn- attribute-value
  "提取属性值，处理标量和数组类型."
  [^Attribute attr]
  (if (.isString attr)
    (.getStringValue attr)
    (if (.isArray attr)
      (let [arr (.getValues attr)]
        (vec (for [i (range (int (.getSize arr)))]
               (.getObject arr i))))
      (or (.getNumericValue attr)
          (.getStringValue attr)))))

(defn- attribute->map
  "将 NetCDF Attribute 转换为 Clojure map."
  [^Attribute attr]
  {:name (.getName attr)
   :type (str (.getDataType attr))
   :length (.getLength attr)
   :value (attribute-value attr)})

(defn- dimension->map
  "将 NetCDF Dimension 转换为 Clojure map."
  [^Dimension dim]
  {:name (.getName dim)
   :length (.getLength dim)
   :unlimited? (.isUnlimited dim)})

(defn- variable-attributes
  "提取变量的所有属性."
  [^Variable var]
  (mapv attribute->map (.getAttributes var)))

(defn- variable-shape
  "提取变量的维度名称列表."
  [^Variable var]
  (mapv #(.getName ^Dimension %) (.getDimensions var)))

(defn- compute-stats
  "计算数组的基本统计信息（最小值、最大值、均值、有效值计数）."
  [^Array arr]
  (let [iter (.getIndexIterator arr)
        vals (loop [acc []]
               (if (.hasNext iter)
                 (let [v (.getObjectNext iter)]
                   (recur (if (and v (not (Double/isNaN (double v))))
                            (conj acc (double v))
                            acc)))
                 acc))]
    (if (seq vals)
      {:count (count vals)
       :min (apply min vals)
       :max (apply max vals)
       :mean (/ (reduce + vals) (count vals))}
      {:count 0 :min nil :max nil :mean nil})))

(defn- read-variable-summary
  "读取变量的统计摘要，不返回完整原始数据."
  [^Variable var]
  (try
    (let [arr (.read var)]
      (compute-stats arr))
    (catch Exception e
      {:error (.getMessage e)})))

(defn- variable->map
  "将 NetCDF Variable 转换为包含元数据和统计摘要的 map."
  [^Variable var]
  {:name (.getName var)
   :datatype (str (.getDataType var))
   :shape (variable-shape var)
   :rank (.getRank var)
   :element-size (.getElementSize var)
   :description (or (.getDescription var) "")
   :units (or (.getUnitsString var) "")
   :attributes (variable-attributes var)
   :data-summary (read-variable-summary var)})

(defn- coordinate-system->map
  "提取坐标系统信息."
  [cs]
  {:name (.getName cs)
   :domain-rank (.getRankDomain cs)})

(defn parse-file
  "解析 NetCDF/HDF5 文件，返回完整的结构描述."
  [filepath]
  (with-open [nc (NetcdfDatasets/openDataset filepath true nil)]
    {:filepath filepath
     :filename (.getName (java.io.File. filepath))
     :global-attrs (mapv attribute->map (.getGlobalAttributes nc))
     :dimensions (mapv dimension->map (.getDimensions nc))
     :variables (mapv variable->map (.getVariables nc))
     :coordinate-systems (mapv coordinate-system->map (.getCoordinateSystems nc))
     :title (some-> nc (.findAttribute "title") (.getStringValue))
     :institution (some-> nc (.findAttribute "institution") (.getStringValue))}))

(defn list-sample-files
  "列出 resources/samples 目录下的所有 nc 文件，通过预置索引文件支持 jar 内运行."
  []
  (when-let [index-url (clojure.java.io/resource "samples/index.edn")]
    (-> (slurp index-url)
        (edn/read-string)
        (vec))))

(defn sample-file-path
  "获取样本文件的可解析路径，支持从 jar 内解压到临时目录."
  [filename]
  (let [resource-path (str "samples/" filename)]
    (if-let [url (clojure.java.io/resource resource-path)]
      (if (= "file" (.getProtocol url))
        (.getPath url)
        (let [temp-file (java.io.File/createTempFile filename ".nc")]
          (.deleteOnExit temp-file)
          (with-open [in (clojure.java.io/input-stream url)]
            (clojure.java.io/copy in temp-file))
          (.getAbsolutePath temp-file)))
      (throw (Exception. (str "Sample file not found: " resource-path))))))

(defn get-variable-data
  "按维度切片读取变量数据，支持 max-points 限制."
  [filepath var-name & {:keys [max-points] :or {max-points 500}}]
  (with-open [nc (NetcdfDatasets/openDataset filepath true nil)]
    (when-let [^Variable var (.findVariable nc var-name)]
      (let [shape (int-array (.getShape var))
            total-size (reduce * 1 shape)]
        (if (<= total-size max-points)
          {:name var-name
           :shape (vec shape)
           :datatype (str (.getDataType var))
           :total-size total-size
           :values (let [arr (.read var)
                         iter (.getIndexIterator arr)]
                     (vec (for [_ (range (min total-size max-points))]
                            (when (.hasNext iter)
                              (.getObjectNext iter)))))}
          {:name var-name
           :shape (vec shape)
           :datatype (str (.getDataType var))
           :total-size total-size
           :note (str "数据量过大，仅返回统计摘要。总计 " total-size " 个点。")
           :stats (read-variable-summary var)})))))
