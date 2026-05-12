(ns user
  "开发环境 REPL 助手."
  (:require
    [integrant.core :as ig]
    [integrant.repl :as ig-repl]
    [nc-viewer.config :as config]))

(ig-repl/set-prep! #(config/read-config :dev))

(def go ig-repl/go)
(def halt ig-repl/halt)
(def reset ig-repl/reset)

(defn restart []
  (halt)
  (go))
