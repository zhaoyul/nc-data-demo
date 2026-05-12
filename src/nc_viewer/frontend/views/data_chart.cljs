(ns nc-viewer.frontend.views.data-chart
  "数据可视化组件，使用 ECharts 展示 NC 变量数据."
  (:require
    [reagent.core :as r]
    [reagent.hooks :as hooks]
    ["echarts" :as echarts]
    [re-frame.core :as rf]
    [nc-viewer.frontend.antd :as antd]))

(defn- init-echart
  "在 DOM 节点上初始化 ECharts 实例."
  [dom-node option]
  (when dom-node
    (let [chart (.init echarts dom-node)]
      (.setOption chart (clj->js option))
      chart)))

(defn- line-chart-option
  "生成折线图配置."
  [values]
  {:title {:text "数据序列" :left "center"}
   :tooltip {:trigger "axis"}
   :grid {:left "10%" :right "10%" :bottom "15%" :top "20%"}
   :xAxis {:type "category"
           :data (clj->js (range (count values)))
           :name "索引"}
   :yAxis {:type "value" :name "值"}
   :series [{:data (clj->js values)
             :type "line"
             :smooth true
             :symbol "circle"
             :symbol-size 6}]})

(defn- heatmap-option
  "生成热力图配置."
  [values rows cols]
  (let [data (for [i (range rows)
                   j (range cols)]
               [j i (nth values (+ (* i cols) j) 0)])]
    {:title {:text "二维数据热力图" :left "center"}
     :tooltip {:position "top"}
     :grid {:left "10%" :right "10%" :bottom "20%" :top "15%"}
     :xAxis {:type "category" :data (clj->js (range cols)) :name "列"}
     :yAxis {:type "category" :data (clj->js (range rows)) :name "行"}
     :visual-map {:min (apply min values)
                  :max (apply max values)
                  :calculable true
                  :orient "horizontal"
                  :left "center"
                  :bottom "0%"}
     :series [{:name "值"
               :type "heatmap"
               :data (clj->js data)
               :emphasis {:item-style {:shadow-blur 10 :shadow-color "rgba(0,0,0,0.5)"}}}]}))

(defn- bar-chart-option
  "生成柱状图配置."
  [values]
  {:title {:text "数据分布" :left "center"}
   :tooltip {:trigger "axis"}
   :grid {:left "10%" :right "10%" :bottom "15%" :top "20%"}
   :xAxis {:type "category"
           :data (clj->js (range (count values)))
           :name "索引"}
   :yAxis {:type "value" :name "值"}
   :series [{:data (clj->js values)
             :type "bar"}]})

(defn- build-chart-option
  "根据数据形状选择合适的图表类型."
  [data]
  (let [shape (:shape data)
        values (mapv #(if (number? %) % 0) (:values data))]
    (cond
      (= 1 (count shape))
      (line-chart-option values)

      (= 2 (count shape))
      (heatmap-option values (first shape) (second shape))

      :else
      (bar-chart-option (take 100 values)))))

(defn- echart-component
  "ECharts 渲染组件，使用 React ref 获取 DOM 节点."
  [option]
  (let [chart-ref (atom nil)
        dom-ref (atom nil)]
    (hooks/use-effect
      (fn []
        (when-let [node @dom-ref]
          (reset! chart-ref (init-echart node option)))
        (fn []
          (when-let [chart @chart-ref]
            (.dispose chart))))
      [option])
    [:div {:ref #(reset! dom-ref %) :style {:width "100%" :height "400px"}}]))

(defn- stats-cards
  "统计数据卡片组."
  [stats]
  [antd/row {:gutter [16 16]}
   (when (:count stats)
     [antd/col {:xs 12 :sm 6}
      [antd/statistic {:title "有效点数" :value (:count stats)}]])
   (when (:min stats)
     [antd/col {:xs 12 :sm 6}
      [antd/statistic {:title "最小值" :value (:min stats) :precision 4}]])
   (when (:max stats)
     [antd/col {:xs 12 :sm 6}
      [antd/statistic {:title "最大值" :value (:max stats) :precision 4}]])
   (when (:mean stats)
     [antd/col {:xs 12 :sm 6}
      [antd/statistic {:title "均值" :value (:mean stats) :precision 4}]])])

(defn- data-table
  "数据预览表格，展示前 50 条."
  [values]
  [antd/table
   {:dataSource (clj->js (map-indexed (fn [idx v] {:index idx :value v})
                                      (take 50 values)))
    :size "small"
    :pagination {:page-size 10}
    :columns (clj->js [{:title "索引" :dataIndex "index" :key "index" :width "30%"}
                       {:title "值" :dataIndex "value" :key "value"
                        :render (fn [v]
                                  (r/as-element
                                    [:span {:style {:font-family "monospace"}}
                                     (if (number? v) (.toFixed v 6) (str v))]))}])}])

(defn chart-panel
  "变量数据展示面板，包含统计、图表和表格."
  [var-data]
  (let [loading? @(rf/subscribe [:variable-loading?])]
    [antd/card
     {:title (str "变量数据: " (or (:name var-data) "未选择"))
      :size "small"
      :style {:margin-top "16px"}}
     (cond
       loading?
       [antd/spin {:tip "加载变量数据中..." :size "large"
                   :style {:display "block" :margin "40px auto"}}]

       (nil? var-data)
       [antd/empty {:description "等待数据加载..."}]

       (:error var-data)
       [antd/alert {:message "加载失败" :description (:error var-data) :type "error"}]

       :else
       [antd/space {:direction "vertical" :size "large" :style {:width "100%"}}
        (when (:stats var-data)
          [stats-cards (:stats var-data)])
        (when (:note var-data)
          [antd/alert {:message "提示" :description (:note var-data) :type "info"}])
        (when (seq (:values var-data))
          [:div.chart-container
           [:f> echart-component (build-chart-option var-data)]])
        (when (seq (:values var-data))
          [data-table (:values var-data)])])]))
