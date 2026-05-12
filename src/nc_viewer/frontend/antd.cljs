(ns nc-viewer.frontend.antd
  "Ant Design 6 组件包装，适配 Reagent."
  (:require
    [reagent.core :as r]
    ["antd" :as antd-module]
    ["@ant-design/icons" :as icons-module]))

(def layout (r/adapt-react-class (.-Layout antd-module)))
(def layout-header (r/adapt-react-class (.-Header (.-Layout antd-module))))
(def layout-sider (r/adapt-react-class (.-Sider (.-Layout antd-module))))
(def layout-content (r/adapt-react-class (.-Content (.-Layout antd-module))))

(def menu (r/adapt-react-class (.-Menu antd-module)))
(def menu-item (r/adapt-react-class (.-Item (.-Menu antd-module))))

(def card (r/adapt-react-class (.-Card antd-module)))
(def table (r/adapt-react-class (.-Table antd-module)))
(def tree (r/adapt-react-class (.-Tree antd-module)))
(def tree-node (r/adapt-react-class (.-TreeNode (.-Tree antd-module))))
(def list-component (r/adapt-react-class (.-List antd-module)))
(def list-item (r/adapt-react-class (.-Item (.-List antd-module))))

(def tag (r/adapt-react-class (.-Tag antd-module)))
(def badge (r/adapt-react-class (.-Badge antd-module)))
(def spin (r/adapt-react-class (.-Spin antd-module)))
(def empty (r/adapt-react-class (.-Empty antd-module)))
(def alert (r/adapt-react-class (.-Alert antd-module)))
(def statistic (r/adapt-react-class (.-Statistic antd-module)))
(def row (r/adapt-react-class (.-Row antd-module)))
(def col (r/adapt-react-class (.-Col antd-module)))
(def divider (r/adapt-react-class (.-Divider antd-module)))
(def space (r/adapt-react-class (.-Space antd-module)))
(def tooltip (r/adapt-react-class (.-Tooltip antd-module)))
(def button (r/adapt-react-class (.-Button antd-module)))
(def upload (r/adapt-react-class (.-Upload antd-module)))
(def select (r/adapt-react-class (.-Select antd-module)))
(def select-option (r/adapt-react-class (.-Option (.-Select antd-module))))

(def file-outlined (r/adapt-react-class (.-FileOutlined icons-module)))
(def database-outlined (r/adapt-react-class (.-DatabaseOutlined icons-module)))
(def bar-chart-outlined (r/adapt-react-class (.-BarChartOutlined icons-module)))
(def info-circle-outlined (r/adapt-react-class (.-InfoCircleOutlined icons-module)))
(def folder-outlined (r/adapt-react-class (.-FolderOutlined icons-module)))
(def arrow-right-outlined (r/adapt-react-class (.-ArrowRightOutlined icons-module)))
