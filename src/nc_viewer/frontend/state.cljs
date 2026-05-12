(ns nc-viewer.frontend.state
  "re-frame 状态管理：事件、订阅和初始状态."
  (:require
    [re-frame.core :as rf]
    [nc-viewer.frontend.api :as api]))

(def default-db
  "应用初始状态."
  {:page :home
   :samples {:loading? false :items [] :error nil}
   :current-file {:name nil :loading? false :data nil :error nil}
   :selected-variable nil
   :variable-data {:loading? false :data nil :error nil}})

(rf/reg-event-db :init-db
  (fn [_ _] default-db))

;; 样本文件
(rf/reg-event-db :samples/load-start
  (fn [db _]
    (assoc-in db [:samples :loading?] true)))

(rf/reg-event-db :samples/load-success
  (fn [db [_ items]]
    (-> db
        (assoc-in [:samples :items] items)
        (assoc-in [:samples :loading?] false)
        (assoc-in [:samples :error] nil))))

(rf/reg-event-db :samples/load-failure
  (fn [db [_ err]]
    (-> db
        (assoc-in [:samples :loading?] false)
        (assoc-in [:samples :error] err))))

(rf/reg-event-fx :samples/load
  (fn [_ _]
    {:db (assoc-in default-db [:samples :loading?] true)
     :api/fetch-samples nil}))

;; 文件结构
(rf/reg-event-fx :file/select
  (fn [{:keys [db]} [_ name]]
    {:db (-> db
            (assoc :selected-variable nil)
            (assoc :variable-data {:loading? false :data nil :error nil})
            (assoc :current-file {:name name :loading? true :data nil :error nil}))
     :api/fetch-structure name}))

(rf/reg-event-db :file/load-success
  (fn [db [_ data]]
    (-> db
        (assoc-in [:current-file :data] data)
        (assoc-in [:current-file :loading?] false))))

(rf/reg-event-db :file/load-failure
  (fn [db [_ err]]
    (-> db
        (assoc-in [:current-file :error] err)
        (assoc-in [:current-file :loading?] false))))

;; 变量数据
(rf/reg-event-fx :variable/select
  (fn [{:keys [db]} [_ var-name]]
    (let [filename (get-in db [:current-file :data :filename])]
      {:db (assoc db :selected-variable var-name
                       :variable-data {:loading? true :data nil :error nil})
       :api/fetch-variable [filename var-name]})))

(rf/reg-event-db :variable/load-success
  (fn [db [_ data]]
    (-> db
        (assoc-in [:variable-data :data] data)
        (assoc-in [:variable-data :loading?] false))))

(rf/reg-event-db :variable/load-failure
  (fn [db [_ err]]
    (-> db
        (assoc-in [:variable-data :error] err)
        (assoc-in [:variable-data :loading?] false))))

;; 订阅
(rf/reg-sub :samples/items
  (fn [db _] (get-in db [:samples :items])))

(rf/reg-sub :samples/loading?
  (fn [db _] (get-in db [:samples :loading?])))

(rf/reg-sub :current-file/data
  (fn [db _] (get-in db [:current-file :data])))

(rf/reg-sub :current-file/loading?
  (fn [db _] (get-in db [:current-file :loading?])))

(rf/reg-sub :selected-variable
  (fn [db _] (:selected-variable db)))

(rf/reg-sub :variable-data
  (fn [db _] (get-in db [:variable-data :data])))

(rf/reg-sub :variable-loading?
  (fn [db _] (get-in db [:variable-data :loading?])))

;; Effects
(rf/reg-fx :api/fetch-samples
  (fn [_]
    (api/fetch-samples
      #(rf/dispatch [:samples/load-success (:samples %)])
      #(rf/dispatch [:samples/load-failure %]))))

(rf/reg-fx :api/fetch-structure
  (fn [name]
    (api/fetch-structure
      name
      #(rf/dispatch [:file/load-success %])
      #(rf/dispatch [:file/load-failure %]))))

(rf/reg-fx :api/fetch-variable
  (fn [[filename var-name]]
    (api/fetch-variable
      filename var-name
      #(rf/dispatch [:variable/load-success %])
      #(rf/dispatch [:variable/load-failure %]))))
