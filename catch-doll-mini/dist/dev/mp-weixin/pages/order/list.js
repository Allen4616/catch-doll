"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "list",
  setup(__props) {
    const status = common_vendor.ref(void 0);
    const orders = common_vendor.ref([]);
    const filters = [
      { label: "全部", value: void 0 },
      { label: "待付款", value: 0 },
      { label: "待发货", value: 1 },
      { label: "待收货", value: 2 },
      { label: "售后", value: 5 }
    ];
    const statusText = {
      0: "待支付",
      1: "待发货",
      2: "待收货",
      3: "已完成",
      4: "已取消",
      5: "退款中",
      6: "已退款",
      7: "待确认运费",
      8: "待确认收款"
    };
    const emptyCopy = {
      undefined: { title: "暂无订单", desc: "去挑选设备、配件或耗材，下单后会显示在这里", action: "去首页逛逛" },
      0: { title: "暂无待付款订单", desc: "已提交未付款的订单会显示在这里", action: "去购物车" },
      1: { title: "暂无待发货订单", desc: "商家确认后会进入发货流程", action: "查看全部" },
      2: { title: "暂无待收货订单", desc: "已发货订单会显示物流与确认收货入口", action: "查看全部" },
      5: { title: "暂无售后记录", desc: "退款、退货或售后申请会显示在这里", action: "查看全部" }
    };
    const emptyState = common_vendor.computed(() => emptyCopy[String(status.value)] || emptyCopy.undefined);
    const getOrderPrimaryAction = (order) => {
      if (order.payStatus === 6) return { label: "重新上传凭证", variant: "danger" };
      if (order.orderStatus === 8 && order.payStatus === 5) return { label: "查看审核进度", variant: "secondary" };
      const actionMap = {
        0: { label: "去支付", variant: "success" },
        1: { label: "查看发货进度", variant: "secondary" },
        2: { label: "确认收货", variant: "success" },
        3: { label: "再买一单", variant: "secondary" },
        4: { label: "查看详情", variant: "ghost" },
        5: { label: "售后进度", variant: "warning" },
        6: { label: "查看退款", variant: "ghost" },
        7: { label: "等待商家确认", variant: "disabled" },
        8: { label: "查看凭证", variant: "secondary" }
      };
      return actionMap[order.orderStatus] || { label: "查看详情", variant: "ghost" };
    };
    const statusTip = (order) => {
      if (order.payStatus === 6) return "对公凭证被拒绝，可重新上传凭证后提交审核";
      const tips = {
        0: "请尽快完成支付，也可提交对公转账凭证",
        1: "商家正在备货，请等待发货",
        2: "商品已发货，收到货后请确认收货",
        3: "订单已完成，可查看订单信息",
        4: order.closeReason || "订单已取消，如仍需购买请重新下单",
        5: "售后处理中，请关注审核结果",
        6: "退款已完成",
        7: "商家确认运费后可继续支付",
        8: "对公凭证审核中，请等待平台确认"
      };
      return tips[order.orderStatus] || "查看详情了解订单进度";
    };
    const statusClass = (orderStatus) => ({
      0: "status-warn",
      1: "status-info",
      2: "status-blue",
      3: "status-success",
      4: "status-gray",
      5: "status-danger",
      6: "status-gray",
      7: "status-warn",
      8: "status-info"
    })[orderStatus] || "status-gray";
    const summaryName = (order) => {
      var _a;
      if ((_a = order.items) == null ? void 0 : _a.length) return order.items[0].goodsName || "查看详情了解商品明细";
      return "查看详情了解商品明细";
    };
    const quantityText = (order) => {
      var _a;
      if (order.quantity) return `共 ${order.quantity} 件`;
      if ((_a = order.items) == null ? void 0 : _a.length) {
        const total = order.items.reduce((sum, item) => sum + Number(item.quantity || 0), 0);
        return total > 0 ? `共 ${total} 件` : `共 ${order.items.length} 件商品`;
      }
      return "商品明细以详情页为准";
    };
    const amountLabel = (order) => order.orderStatus === 0 ? "应付" : "实付";
    const formatAmount = (amount) => Number(amount || 0).toFixed(2);
    const switchStatus = (value) => {
      status.value = value;
      loadData();
    };
    const loadData = async () => {
      if (!utils_api.requireLogin()) return;
      const data = await utils_api.api.orderList({ page: 1, size: 50, status: status.value });
      orders.value = data.records || [];
    };
    const goDetail = (id, focus = "") => {
      const query = focus ? `&focus=${focus}` : "";
      common_vendor.index.navigateTo({ url: `/pages/order/detail?id=${id}${query}` });
    };
    const handlePrimaryAction = (order) => {
      const action = getOrderPrimaryAction(order);
      if (action.variant === "disabled") {
        common_vendor.index.showToast({ title: "等待商家确认后再继续操作", icon: "none" });
        goDetail(order.id);
        return;
      }
      if (order.orderStatus === 2) {
        goDetail(order.id, "receive");
        return;
      }
      if (order.orderStatus === 3 && order.goodsId) {
        common_vendor.index.navigateTo({ url: `/pages/goods/detail?id=${order.goodsId}` });
        return;
      }
      goDetail(order.id, action.label.includes("凭证") || action.label.includes("支付") ? "payment" : "");
    };
    const handleEmptyAction = () => {
      if (status.value === void 0) {
        common_vendor.index.switchTab({ url: "/pages/index/index" });
        return;
      }
      if (status.value === 0) {
        common_vendor.index.switchTab({ url: "/pages/cart/cart" });
        return;
      }
      switchStatus(void 0);
    };
    common_vendor.onLoad((options) => {
      if (options.status !== void 0 && options.status !== "") {
        status.value = Number(options.status);
      }
    });
    common_vendor.onShow(loadData);
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.f(filters, (item, k0, i0) => {
          return {
            a: common_vendor.t(item.label),
            b: item.label,
            c: status.value === item.value ? 1 : "",
            d: common_vendor.o(($event) => switchStatus(item.value), item.label)
          };
        }),
        b: orders.value.length
      }, orders.value.length ? {
        c: common_vendor.f(orders.value, (item, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(item.orderNo || item.id),
            b: common_vendor.t(statusText[item.orderStatus] || "未知状态"),
            c: common_vendor.n(statusClass(item.orderStatus)),
            d: item.goodsImage
          }, item.goodsImage ? {
            e: common_vendor.unref(utils_api.resolveAssetUrl)(item.goodsImage)
          } : {}, {
            f: common_vendor.t(item.goodsName || summaryName(item)),
            g: common_vendor.t(quantityText(item)),
            h: item.createTime
          }, item.createTime ? {
            i: common_vendor.t(item.createTime)
          } : {}, {
            j: common_vendor.t(statusTip(item)),
            k: common_vendor.t(amountLabel(item)),
            l: common_vendor.t(formatAmount(item.payAmount)),
            m: common_vendor.o(($event) => goDetail(item.id), item.id),
            n: common_vendor.t(getOrderPrimaryAction(item).label),
            o: common_vendor.n(getOrderPrimaryAction(item).variant),
            p: common_vendor.o(($event) => handlePrimaryAction(item), item.id),
            q: item.id,
            r: common_vendor.o(($event) => goDetail(item.id), item.id)
          });
        })
      } : {
        d: common_vendor.t(emptyState.value.title),
        e: common_vendor.t(emptyState.value.desc),
        f: common_vendor.t(emptyState.value.action),
        g: common_vendor.o(handleEmptyAction, "73")
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-80f8e5f8"]]);
wx.createPage(MiniProgramPage);
