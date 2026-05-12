(ns nc-viewer.server
  "Jetty HTTP 服务器，使用 Integrant 生命周期管理."
  (:require
    [integrant.core :as ig]
    [ring.adapter.jetty :as jetty]
    [nc-viewer.web.middleware :as middleware]))

(defmethod ig/init-key :nc-viewer.server/server
  [_ {:keys [handler port join?]}]
  (println (str "Starting server on port " port))
  (jetty/run-jetty (middleware/wrap-base handler) {:port port :join? join?}))

(defmethod ig/halt-key! :nc-viewer.server/server
  [_ server]
  (when server
    (.stop server)
    (println "Server stopped.")))
