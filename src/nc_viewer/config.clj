(ns nc-viewer.config
  "配置加载，使用 Aero 解析 system.edn 并转换为 Integrant 配置."
  (:require
    [aero.core :as aero]
    [clojure.java.io :as io]
    [integrant.core :as ig]))

(defn- resolve-refs
  "递归遍历配置，将 [:ref key] 向量替换为 Integrant 引用."
  [x]
  (cond
    (and (vector? x) (= (first x) :ref) (= 2 (count x)))
    (ig/ref (second x))

    (map? x)
    (into {} (map (fn [[k v]] [k (resolve-refs v)]) x))

    (vector? x)
    (mapv resolve-refs x)

    (seq? x)
    (map resolve-refs x)

    :else x))

(defn read-config
  "读取系统配置，默认使用 :default profile."
  ([]
   (read-config :default))
  ([profile]
   (-> (io/resource "system.edn")
       (aero/read-config {:profile profile})
       (resolve-refs))))
