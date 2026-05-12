(ns nc-viewer.web.controllers.nc
  "NC 数据 API 控制器."
  (:require
    [ring.util.response :as response]
    [nc-viewer.nc.parser :as parser]))

(defn list-samples
  "列出所有预置的示例 nc 文件."
  [_request]
  (response/response
    {:samples (parser/list-sample-files)}))

(defn get-structure
  "获取指定 nc 文件的完整结构（维度、变量、属性）."
  [request]
  (let [filename (get-in request [:query-params "file"])]
    (if filename
      (try
        (let [filepath (parser/sample-file-path filename)]
          (response/response (assoc (parser/parse-file filepath) :filename filename)))
        (catch Exception e
          (-> {:error/code :file/not-found
               :error/message (.getMessage e)}
              response/response
              (response/status 404))))
      (-> {:error/code :param/missing
           :error/message "缺少 file 参数"}
          response/response
          (response/status 400)))))

(defn get-variable-data
  "获取指定变量的切片数据."
  [request]
  (let [filename (get-in request [:query-params "file"])
        var-name (get-in request [:query-params "var"])
        max-points (or (some-> (get-in request [:query-params "max"]) Integer/parseInt)
                       500)]
    (if (and filename var-name)
      (try
        (let [filepath (parser/sample-file-path filename)]
          (response/response
            (assoc (parser/get-variable-data filepath var-name :max-points max-points)
                   :filename filename)))
        (catch Exception e
          (-> {:error/code :file/not-found
               :error/message (.getMessage e)}
              response/response
              (response/status 404))))
      (-> {:error/code :param/missing
           :error/message "缺少 file 或 var 参数"}
          response/response
          (response/status 400)))))

(defn upload-file
  "接收上传的 nc 文件，解析并返回结构信息."
  [request]
  (let [temp-file (get-in request [:params :file :tempfile])]
    (if temp-file
      (try
        (response/response (parser/parse-file (.getAbsolutePath temp-file)))
        (finally
          (.delete temp-file)))
      (-> {:error/code :upload/missing
           :error/message "未上传文件"}
          response/response
          (response/status 400)))))
