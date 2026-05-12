(ns nc-viewer.web.middleware
  "Ring 中间件栈，包含 CORS、JSON、异常处理和静态文件服务."
  (:require
    [ring.middleware.defaults :as defaults]
    [ring.middleware.resource :as resource]
    [ring.middleware.content-type :as content-type]
    [ring.middleware.multipart-params :as multipart]
    [ring.middleware.json :as ring.json]
    [ring.util.response :as response]
    [muuntaja.core :as muuntaja]
    [muuntaja.middleware :as muuntaja.middleware]))

(defn wrap-exception
  "捕获异常并返回 JSON 错误响应."
  [handler]
  (fn [request]
    (try
      (handler request)
      (catch Exception e
        (let [msg (.getMessage e)]
          (println "Error:" msg)
          (-> {:error/code :server/internal-error
               :error/message msg}
              response/response
              (response/status 500)
              (response/content-type "application/json")))))))

(defn wrap-sample-files
  "提供 /samples/* 静态文件服务，用于前端获取预置 nc 文件."
  [handler]
  (fn [request]
    (or (response/resource-response (:uri request) {:root "samples"})
        (handler request))))

(defn wrap-base
  "组装完整的中间件栈."
  [handler]
  (-> handler
      (wrap-exception)
      (wrap-sample-files)
      (resource/wrap-resource "public")
      (multipart/wrap-multipart-params)
      (muuntaja.middleware/wrap-format muuntaja/instance)
      (ring.json/wrap-json-response)
      (defaults/wrap-defaults (assoc-in defaults/api-defaults [:responses :content-types] false))))
