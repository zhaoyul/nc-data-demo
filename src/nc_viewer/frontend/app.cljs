(ns nc-viewer.frontend.app
  "前端应用入口，初始化 React 根组件和全局状态."
  (:require
    [reagent.core :as r]
    [reagent.dom.client :as rdc]
    [re-frame.core :as rf]
    [nc-viewer.frontend.state]
    [nc-viewer.frontend.views.home :as home]))

(defonce root (atom nil))

(defn app
  "根组件."
  []
  [home/page])

(defn mount
  "挂载应用到 DOM."
  []
  (when-let [r @root]
    (rdc/render r [app])))

(defn init
  "初始化应用：启用函数组件编译器、创建根、挂载、加载样本数据."
  []
  (r/set-default-compiler! (r/create-compiler {:function-components true}))
  (rf/dispatch-sync [:init-db])
  (rf/dispatch [:samples/load])
  (let [container (.getElementById js/document "app")]
    (reset! root (rdc/create-root container))
    (mount)))
