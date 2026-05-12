(ns nc-viewer.frontend.views.home
  "主页面布局：左侧文件列表 + 右侧结构展示与数据可视化."
  (:require
    [re-frame.core :as rf]
    [reagent.core :as r]
    [nc-viewer.frontend.antd :as antd]
    [nc-viewer.frontend.views.file-browser :as file-browser]
    [nc-viewer.frontend.views.structure-tree :as structure-tree]
    [nc-viewer.frontend.views.data-chart :as data-chart]))

(defn- header []
  [antd/layout-header
   {:style {:background "#001529"
            :color "#fff"
            :font-size "18px"
            :font-weight "bold"
            :display "flex"
            :align-items "center"
            :padding "0 24px"}}
   [antd/database-outlined {:style {:margin-right "12px" :font-size "22px"}}]
   "NC 数据解析展示系统"])

(defn- file-sider []
  (let [samples @(rf/subscribe [:samples/items])
        loading? @(rf/subscribe [:samples/loading?])]
    [antd/layout-sider
     {:width 280
      :style {:background "#fff"
              :border-right "1px solid #f0f0f0"}}
     [antd/card
      {:title "示例文件"
       :size "small"
       :style {:border "none"}}
      (if loading?
        [antd/spin {:tip "加载中..."}]
        [file-browser/sample-list samples])]]))

(defn- main-content []
  (let [file-data @(rf/subscribe [:current-file/data])
        loading? @(rf/subscribe [:current-file/loading?])
        selected-var @(rf/subscribe [:selected-variable])
        var-data @(rf/subscribe [:variable-data])]
    [antd/layout-content
     {:style {:padding "24px"
              :background "#f0f2f5"
              :min-height "calc(100vh - 64px)"
              :overflow-y "auto"}}
     [antd/row {:gutter [16 16]}
      [antd/col {:span 24}
       (if loading?
         [antd/spin {:tip "解析 NetCDF 结构中..." :size "large"
                     :style {:display "block" :margin "80px auto"}}]
         (if file-data
           [antd/space {:direction "vertical" :size "large" :style {:width "100%"}}
            [structure-tree/structure-panel file-data]
            (when selected-var
              [data-chart/chart-panel var-data])]
           [antd/empty
            {:description "请从左侧选择一个示例文件查看解析结果"}]))]]]))

(defn page
  "主页面组件."
  []
  [antd/layout
   [header]
   [antd/layout
    [file-sider]
    [main-content]]])
