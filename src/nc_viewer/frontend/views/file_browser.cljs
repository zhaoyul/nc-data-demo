(ns nc-viewer.frontend.views.file-browser
  "文件浏览器组件：展示预置 nc 文件列表并触发解析."
  (:require
    [re-frame.core :as rf]
    [reagent.core :as r]
    [nc-viewer.frontend.antd :as antd]))

(defn- format-size
  "将字节大小格式化为人类可读字符串."
  [bytes]
  (cond
    (>= bytes 1048576) (str (.toFixed (/ bytes 1048576) 2) " MB")
    (>= bytes 1024) (str (.toFixed (/ bytes 1024) 2) " KB")
    :else (str bytes " B")))

(defn- sample-item
  "单个文件项组件."
  [sample]
  (let [name (:name sample)
        current-name (get-in @(rf/subscribe [:current-file/data]) [:filename])]
    [antd/list-item
     {:key name
      :style {:cursor "pointer"
              :padding "8px 12px"
              :border-radius "4px"
              :background (if (= name current-name) "#e6f7ff" "transparent")
              :border-bottom "1px solid #f0f0f0"}
      :on-click (fn [_]
                  (rf/dispatch [:file/select name]))}
     [antd/space {:direction "vertical" :size 0 :style {:width "100%"}}
      [antd/space
       [antd/file-outlined]
       [:span {:style {:font-weight 500}} name]]
      [antd/tag {:color "blue" :size "small"}
       (format-size (:size sample))]]]))

(defn sample-list
  "样本文件列表组件."
  [samples]
  [antd/list-component
   {:dataSource (clj->js samples)
    :renderItem (fn [item]
                  (r/as-element [sample-item (js->clj item :keywordize-keys true)]))
    :locale {:emptyText "暂无示例文件"}}])
