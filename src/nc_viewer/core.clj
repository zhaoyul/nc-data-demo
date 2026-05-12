(ns nc-viewer.core
  "程序入口，启动 Integrant 系统."
  (:require
    [integrant.core :as ig]
    [nc-viewer.config :as config]
    [nc-viewer.server]
    [nc-viewer.web.routes])
  (:gen-class))

(defn -main
  "主入口，读取配置并启动系统."
  [& _args]
  (let [system-config (config/read-config)]
    (ig/init system-config)))
