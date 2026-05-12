(ns nc-viewer.frontend.api
  "后端 API 客户端封装."
  (:require
    [ajax.core :as ajax]))

(defn- request
  "发送 HTTP 请求."
  [{:keys [method uri params on-success on-error]}]
  (ajax/ajax-request
    {:method method
     :uri uri
     :params params
     :format (ajax/json-request-format)
     :response-format (ajax/json-response-format {:keywords? true})
     :handler (fn [[ok result]]
                (if ok
                  (on-success result)
                  (on-error result)))}))

(defn fetch-samples
  "获取预置示例文件列表."
  [on-success on-error]
  (request {:method :get
            :uri "/api/nc/samples"
            :on-success on-success
            :on-error on-error}))

(defn fetch-structure
  "获取 nc 文件结构."
  [filepath on-success on-error]
  (request {:method :get
            :uri "/api/nc/structure"
            :params {:file filepath}
            :on-success on-success
            :on-error on-error}))

(defn fetch-variable
  "获取变量数据."
  [filepath var-name on-success on-error]
  (request {:method :get
            :uri "/api/nc/variable"
            :params {:file filepath :var var-name :max 2000}
            :on-success on-success
            :on-error on-error}))
