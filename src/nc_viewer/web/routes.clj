(ns nc-viewer.web.routes
  "Reitit 路由定义，聚合所有 API 路由."
  (:require
    [integrant.core :as ig]
    [reitit.ring :as ring]
    [nc-viewer.web.controllers.nc :as nc]))

(defn api-routes
  "API 路由集合."
  []
  [["/api/nc"
    ["/samples"
     {:get {:handler nc/list-samples}}]
    ["/structure"
     {:get {:handler nc/get-structure}}]
    ["/variable"
     {:get {:handler nc/get-variable-data}}]
    ["/upload"
     {:post {:handler nc/upload-file}}]]])

(defn app-routes
  "组装所有路由，包含 API 和前端回退."
  []
  (ring/router
    (api-routes)
    {:data {:middleware []}}))

(defn app-handler
  "创建 Ring handler，API 路由未匹配时返回 index.html."
  []
  (ring/ring-handler
    (app-routes)
    (constantly {:status 200
                 :headers {"Content-Type" "text/html"}
                 :body (slurp (clojure.java.io/resource "public/index.html"))})))

(defmethod ig/init-key :nc-viewer.web.routes/app
  [_ _opts]
  (app-handler))

(defmethod ig/init-key :nc-viewer.web.routes/routes
  [_ _opts]
  {})
