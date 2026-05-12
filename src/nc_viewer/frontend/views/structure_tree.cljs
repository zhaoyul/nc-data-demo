(ns nc-viewer.frontend.views.structure-tree
  "NC 文件结构树形展示组件：维度、变量、属性、坐标系统."
  (:require
    [re-frame.core :as rf]
    [reagent.core :as r]
    [nc-viewer.frontend.antd :as antd]))

(defn- attr-table
  "属性表格组件."
  [attrs]
  [antd/table
   {:dataSource (clj->js attrs)
    :size "small"
    :pagination false
    :columns (clj->js [{:title "名称" :dataIndex "name" :key "name" :width "20%"}
                       {:title "类型" :dataIndex "type" :key "type" :width "15%"}
                       {:title "长度" :dataIndex "length" :key "length" :width "10%"}
                       {:title "值" :dataIndex "value"
                        :key "value"
                        :render (fn [v]
                                  (r/as-element
                                    [:span {:style {:font-family "monospace" :font-size "12px"}}
                                     (pr-str (if (vector? v) (take 10 v) v))]))}])}])

(defn- dim-tags
  "维度标签组."
  [dims]
  [antd/space {:wrap true}
   (for [d dims]
     ^{:key (:name d)}
     [antd/tag {:color "green"}
      (str (:name d) " (" (:length d) ")")])])

(defn- var-card
  "变量卡片组件."
  [var-info]
  (let [selected @(rf/subscribe [:selected-variable])
        name (:name var-info)]
    [antd/card
     {:title (str name " [" (:datatype var-info) "]")
      :size "small"
      :style {:margin-bottom "8px"
              :cursor "pointer"
              :border-color (if (= name selected) "#1890ff" "#f0f0f0")}
      :on-click (fn [_]
                  (rf/dispatch [:variable/select name]))}
     [antd/space {:direction "vertical" :size "small" :style {:width "100%"}}
      (when (seq (:units var-info))
        [antd/tag {:color "purple"} (:units var-info)])
      [dim-tags (mapv #(hash-map :name % :length nil) (:shape var-info))]
      (when-let [stats (:data-summary var-info)]
        [antd/row {:gutter 16}
         (when (:min stats)
           [antd/col [antd/statistic {:title "最小值" :value (:min stats) :precision 4}]])
         (when (:max stats)
           [antd/col [antd/statistic {:title "最大值" :value (:max stats) :precision 4}]])
         (when (:mean stats)
           [antd/col [antd/statistic {:title "均值" :value (:mean stats) :precision 4}]])
         (when (:count stats)
           [antd/col [antd/statistic {:title "有效点数" :value (:count stats)}]])])]]))

(defn- global-attrs-panel
  "全局属性面板."
  [attrs]
  [antd/card
   {:title "全局属性"
    :size "small"
    :style {:margin-bottom "16px"}}
   [attr-table attrs]])

(defn- dimensions-panel
  "维度信息面板."
  [dims]
  [antd/card
   {:title "维度结构"
    :size "small"
    :style {:margin-bottom "16px"}}
   [antd/table
    {:dataSource (clj->js dims)
     :size "small"
     :pagination false
     :columns (clj->js [{:title "名称" :dataIndex "name" :key "name"}
                        {:title "长度" :dataIndex "length" :key "length"}
                        {:title "无限维度" :dataIndex "unlimited?"
                         :key "unlimited?"
                         :render (fn [v]
                                   (r/as-element
                                     (if v
                                       [antd/tag {:color "red"} "是"]
                                       [antd/tag {:color "default"} "否"])))}])}]])

(defn- variables-panel
  "变量列表面板."
  [vars]
  [antd/card
   {:title (str "变量 (" (count vars) ")")
    :size "small"
    :style {:margin-bottom "16px"}}
   [antd/space {:direction "vertical" :size "small" :style {:width "100%"}}
    (for [v vars]
      ^{:key (:name v)}
      [var-card v])]])

(defn- coord-systems-panel
  "坐标系统面板."
  [systems]
  (when (seq systems)
    [antd/card
     {:title "坐标系统"
      :size "small"
      :style {:margin-bottom "16px"}}
     [antd/table
      {:dataSource (clj->js systems)
       :size "small"
       :pagination false
       :columns (clj->js [{:title "名称" :dataIndex "name" :key "name"}
                          {:title "投影" :dataIndex "projection" :key "projection"}
                          {:title "域秩" :dataIndex "domain-rank" :key "domain-rank"}])}]]))

(defn structure-panel
  "完整结构展示面板，聚合所有子面板."
  [data]
  [antd/space {:direction "vertical" :size "middle" :style {:width "100%"}}
   [antd/row {:gutter [16 16]}
    [antd/col {:span 24}
     [:h2 {:style {:margin 0}}
      [antd/folder-outlined {:style {:margin-right "8px"}}]
      (:filename data)]]]
   (when (seq (:global-attrs data))
     [global-attrs-panel (:global-attrs data)])
   (when (seq (:dimensions data))
     [dimensions-panel (:dimensions data)])
   (when (seq (:coordinate-systems data))
     [coord-systems-panel (:coordinate-systems data)])
   (when (seq (:variables data))
     [variables-panel (:variables data)])])
