(ns build
  "构建脚本，打包单 uberjar 包含后端、前端静态资源和示例数据."
  (:require [clojure.tools.build.api :as b]))

(def lib 'nc-viewer/nc-viewer)
(def version "1.0.0")
(def class-dir "target/classes")
(def basis (b/create-basis {:project "deps.edn"}))
(def uber-file (format "target/nc-viewer-%s.jar" version))
(def uber-file-latest "target/nc-viewer.jar")

(defn clean
  "清理构建目录."
  [_]
  (b/delete {:path "target"}))

(defn uber
  "打包 uberjar，包含后端、前端静态资源和示例 nc 文件."
  [_]
  (clean nil)
  (b/copy-dir {:src-dirs ["src" "resources"]
               :target-dir class-dir})
  (b/compile-clj {:basis basis
                  :src-dirs ["src"]
                  :class-dir class-dir
                  :namespaces '[nc-viewer.core]})
  (b/uber {:class-dir class-dir
           :uber-file uber-file
           :basis basis
           :main 'nc-viewer.core})
  (b/copy-file {:src uber-file
                :target uber-file-latest})
  (println "Uberjar created:" uber-file))
