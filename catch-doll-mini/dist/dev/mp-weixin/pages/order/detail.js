"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "detail",
  setup(__props) {
    const order = common_vendor.ref({});
    const orderId = common_vendor.ref(null);
    const voucherUrl = common_vendor.ref("");
    const timelineNodes = common_vendor.ref([]);
    const timelineNotice = common_vendor.ref("");
    const focusTarget = common_vendor.ref("");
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
    const statusDesc = {
      0: { title: "待支付", desc: "请在订单有效期内完成支付或提交对公凭证" },
      1: { title: "待发货", desc: "商家正在处理订单，请等待发货" },
      2: { title: "待收货", desc: "商品已发货，收到货后请确认收货" },
      3: { title: "交易完成", desc: "订单已完成，可查看订单信息" },
      4: { title: "订单已取消", desc: "如仍需购买，请重新下单" },
      5: { title: "售后处理中", desc: "平台会根据申请与凭证处理售后" },
      6: { title: "退款完成", desc: "款项已按原支付方式或平台规则处理" },
      7: { title: "待确认运费", desc: "商家确认运费后可继续支付" },
      8: { title: "待确认收款", desc: "对公凭证审核中，请等待平台确认" }
    };
    const operatorText = {
      1: "用户操作",
      2: "商家处理",
      3: "系统/平台处理"
    };
    const statusMeta = common_vendor.computed(() => {
      if (order.value.payStatus === 6) {
        return { title: "凭证被拒绝", desc: "对公凭证未通过审核，可重新上传后提交" };
      }
      return statusDesc[order.value.orderStatus] || { title: "订单详情", desc: "查看订单状态和履约进度" };
    });
    const canOnlinePay = common_vendor.computed(() => order.value.orderStatus === 0 && order.value.payType !== 3 && order.value.payStatus !== 6);
    const canSubmitPublicTransfer = common_vendor.computed(() => order.value.orderStatus === 0 || order.value.payStatus === 6);
    const publicTransferStatusText = common_vendor.computed(() => {
      if (order.value.orderStatus === 8 && order.value.payStatus === 5) return "对公凭证审核中，请等待平台确认收款。";
      if (order.value.payStatus === 6) return "对公凭证被拒绝，请根据原因重新上传凭证。";
      if (canSubmitPublicTransfer.value) return "上传转账凭证后进入审核中。";
      return "";
    });
    const bottomPrimaryAction = common_vendor.computed(() => {
      if (order.value.payStatus === 6) return { label: "重新上传凭证", variant: "danger" };
      const actionMap = {
        0: { label: "去支付", variant: "success" },
        1: { label: "查看发货进度", variant: "secondary" },
        2: { label: "确认收货", variant: "success" },
        3: { label: "再买一单", variant: "secondary" },
        4: { label: "返回首页", variant: "secondary" },
        5: { label: "查看售后进度", variant: "warning" },
        6: { label: "查看退款", variant: "secondary" },
        7: { label: "等待商家确认", variant: "disabled" },
        8: { label: "查看凭证", variant: "secondary" }
      };
      return actionMap[order.value.orderStatus] || { label: "查看订单", variant: "secondary" };
    });
    const statusClass = (orderStatus) => ({
      0: "head-warn",
      1: "head-info",
      2: "head-blue",
      3: "head-success",
      4: "head-gray",
      5: "head-danger",
      6: "head-gray",
      7: "head-warn",
      8: "head-info"
    })[orderStatus] || "head-gray";
    const formatAmount = (amount) => Number(amount || 0).toFixed(2);
    const loadData = async () => {
      order.value = await utils_api.api.orderDetail(orderId.value);
      voucherUrl.value = order.value.payVoucherUrl || "";
      await loadTimeline();
    };
    const loadTimeline = async () => {
      timelineNotice.value = "";
      try {
        const data = await utils_api.api.orderLog(orderId.value);
        const logs = normalizeLogs(data);
        if (logs.length) {
          timelineNodes.value = logs.map(logToTimelineNode).sort((a, b) => String(a.time || "").localeCompare(String(b.time || "")));
          return;
        }
        timelineNotice.value = "状态记录暂不可用，已根据订单信息生成基础时间线";
      } catch (error) {
        timelineNotice.value = "状态记录暂不可用，已根据订单信息生成基础时间线";
      }
      timelineNodes.value = buildFallbackTimeline(order.value);
    };
    const normalizeLogs = (data) => {
      if (Array.isArray(data)) return data;
      if (Array.isArray(data == null ? void 0 : data.records)) return data.records;
      if (Array.isArray(data == null ? void 0 : data.list)) return data.list;
      return [];
    };
    const logToTimelineNode = (log) => {
      const title = log.remark || statusText[log.newStatus] || "订单状态更新";
      return {
        title,
        desc: log.oldStatus !== void 0 && log.newStatus !== void 0 ? `${statusText[log.oldStatus] || "上一状态"} → ${statusText[log.newStatus] || "当前状态"}` : "",
        time: log.createTime,
        source: operatorText[log.operatorType] || "平台记录",
        abnormal: [4, 5, 6].includes(Number(log.newStatus))
      };
    };
    const buildFallbackTimeline = (detail) => {
      const nodes = [];
      nodes.push({
        title: "订单创建",
        desc: "订单已提交，等待后续处理",
        time: detail.createTime,
        source: "平台记录"
      });
      if (detail.freightConfirmTime) {
        nodes.push({ title: "商家已确认运费", desc: "可继续支付或提交对公凭证", time: detail.freightConfirmTime, source: "商家处理" });
      }
      if (detail.payTime) {
        nodes.push({ title: "支付成功", desc: "订单进入履约流程", time: detail.payTime, source: "用户操作" });
      }
      if (detail.payConfirmTime) {
        nodes.push({ title: "平台确认收款", desc: "对公收款已确认", time: detail.payConfirmTime, source: "平台记录" });
      }
      if (detail.shipTime) {
        nodes.push({ title: "商家已发货", desc: shippingText(detail), time: detail.shipTime, source: "商家处理" });
      }
      nodes.push({
        title: statusText[detail.orderStatus] || "当前状态",
        desc: statusMeta.value.desc || "查看当前订单进度",
        time: detail.updateTime || detail.createTime,
        source: "平台记录",
        abnormal: [4, 5, 6].includes(Number(detail.orderStatus)) || detail.payStatus === 6
      });
      return nodes;
    };
    const shippingText = (detail) => {
      const company = detail.shipCompany || "物流信息";
      const no = detail.shipNo ? ` ${detail.shipNo}` : "";
      return `${company}${no}`;
    };
    const parsePayParams = (payment) => {
      if (!payment || !payment.payParams) return {};
      if (typeof payment.payParams === "string") return JSON.parse(payment.payParams);
      return payment.payParams;
    };
    const payOnline = async () => {
      const payment = await utils_api.api.payOrder(orderId.value);
      const payParams = parsePayParams(payment);
      await common_vendor.index.requestPayment({
        timeStamp: payParams.timeStamp,
        nonceStr: payParams.nonceStr,
        package: payParams.package,
        signType: payParams.signType || "HMAC-SHA256",
        paySign: payParams.paySign
      });
      common_vendor.index.showToast({ title: "支付请求已提交", icon: "success" });
      loadData();
    };
    const chooseVoucher = async () => {
      const res = await common_vendor.index.chooseImage({ count: 1 });
      const url = await utils_api.api.uploadImage(res.tempFilePaths[0]);
      voucherUrl.value = typeof url === "string" ? url : url.url;
      focusTarget.value = "payment";
      common_vendor.index.showToast({ title: "凭证已选择，请继续点击提交凭证", icon: "none" });
    };
    const submitVoucher = async () => {
      if (!voucherUrl.value) {
        common_vendor.index.showToast({ title: "请先上传凭证", icon: "none" });
        return;
      }
      await utils_api.api.submitPublicTransfer({ orderId: orderId.value, voucherUrl: voucherUrl.value, transferAmount: order.value.payAmount });
      common_vendor.index.showToast({ title: "凭证已提交", icon: "success" });
      loadData();
    };
    const confirmReceive = async () => {
      const result = await common_vendor.index.showModal({
        title: "确认收货",
        content: "请确认已收到商品，确认后订单将进入完成状态。",
        confirmText: "确认收货"
      });
      if (!result.confirm) return;
      await utils_api.api.confirmOrder(orderId.value);
      common_vendor.index.showToast({ title: "已确认收货", icon: "success" });
      loadData();
    };
    const handleBottomPrimaryAction = () => {
      var _a, _b;
      if (order.value.payStatus === 6) {
        chooseVoucher();
        return;
      }
      if (order.value.orderStatus === 0 && canOnlinePay.value) {
        payOnline();
        return;
      }
      if (order.value.orderStatus === 2) {
        confirmReceive();
        return;
      }
      if (order.value.orderStatus === 3 && ((_b = (_a = order.value.items) == null ? void 0 : _a[0]) == null ? void 0 : _b.goodsId)) {
        common_vendor.index.navigateTo({ url: `/pages/goods/detail?id=${order.value.items[0].goodsId}` });
        return;
      }
      if (order.value.orderStatus === 4) {
        common_vendor.index.switchTab({ url: "/pages/index/index" });
        return;
      }
      if (order.value.orderStatus === 7) {
        common_vendor.index.showToast({ title: "等待商家确认运费", icon: "none" });
        return;
      }
      common_vendor.index.showToast({ title: bottomPrimaryAction.value.label, icon: "none" });
    };
    const goRefund = () => common_vendor.index.navigateTo({ url: `/pages/refund/apply?orderId=${orderId.value}&amount=${order.value.payAmount}` });
    common_vendor.onLoad((options) => {
      orderId.value = Number(options.id);
      focusTarget.value = options.focus || "";
      loadData();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.t(statusMeta.value.title),
        b: common_vendor.t(statusMeta.value.desc),
        c: common_vendor.t(statusText[order.value.orderStatus] || "未知状态"),
        d: common_vendor.t(order.value.orderNo || "-"),
        e: common_vendor.t(formatAmount(order.value.payAmount)),
        f: common_vendor.n(statusClass(order.value.orderStatus)),
        g: timelineNotice.value
      }, timelineNotice.value ? {
        h: common_vendor.t(timelineNotice.value)
      } : {}, {
        i: common_vendor.f(timelineNodes.value, (node, index, i0) => {
          return common_vendor.e({
            a: common_vendor.t(node.title),
            b: node.desc
          }, node.desc ? {
            c: common_vendor.t(node.desc)
          } : {}, {
            d: node.time
          }, node.time ? {
            e: common_vendor.t(node.time)
          } : {}, {
            f: node.source
          }, node.source ? {
            g: common_vendor.t(node.source)
          } : {}, {
            h: `${node.title}-${index}`,
            i: index === timelineNodes.value.length - 1 ? 1 : "",
            j: node.abnormal ? 1 : ""
          });
        }),
        j: common_vendor.t(order.value.receiverName || "-"),
        k: common_vendor.t(order.value.receiverPhone || ""),
        l: common_vendor.t(order.value.receiverAddress || "暂无收货地址"),
        m: common_vendor.f(order.value.items || [], (item, k0, i0) => {
          return {
            a: common_vendor.unref(utils_api.resolveAssetUrl)(item.goodsImage),
            b: common_vendor.t(item.goodsName),
            c: common_vendor.t(formatAmount(item.price)),
            d: common_vendor.t(item.quantity),
            e: item.id
          };
        }),
        n: common_vendor.t(formatAmount(order.value.totalAmount || order.value.payAmount)),
        o: common_vendor.t(order.value.orderStatus === 7 ? "待商家确认" : `¥${formatAmount(order.value.freight)}`),
        p: common_vendor.t(formatAmount(order.value.discountAmount)),
        q: common_vendor.t(formatAmount(order.value.payAmount)),
        r: canOnlinePay.value || canSubmitPublicTransfer.value || publicTransferStatusText.value
      }, canOnlinePay.value || canSubmitPublicTransfer.value || publicTransferStatusText.value ? common_vendor.e({
        s: publicTransferStatusText.value
      }, publicTransferStatusText.value ? {
        t: common_vendor.t(publicTransferStatusText.value)
      } : {}, {
        v: order.value.payVoucherUrl
      }, order.value.payVoucherUrl ? {
        w: common_vendor.t(order.value.payVoucherUrl)
      } : {}, {
        x: canOnlinePay.value
      }, canOnlinePay.value ? {
        y: common_vendor.o(payOnline, "11")
      } : {}, {
        z: canSubmitPublicTransfer.value
      }, canSubmitPublicTransfer.value ? {
        A: common_vendor.t(order.value.payStatus === 6 ? "重新上传凭证" : "上传对公凭证"),
        B: common_vendor.o(chooseVoucher, "2b")
      } : {}, {
        C: canSubmitPublicTransfer.value
      }, canSubmitPublicTransfer.value ? {
        D: voucherUrl.value,
        E: common_vendor.o(($event) => voucherUrl.value = $event.detail.value, "5f")
      } : {}, {
        F: canSubmitPublicTransfer.value
      }, canSubmitPublicTransfer.value ? {
        G: common_vendor.t(order.value.payStatus === 6 ? "重新提交对公凭证" : "提交对公凭证"),
        H: common_vendor.o(submitVoucher, "6b")
      } : {}, {
        I: focusTarget.value === "payment" ? 1 : ""
      }) : {}, {
        J: [1, 2].includes(order.value.orderStatus)
      }, [1, 2].includes(order.value.orderStatus) ? {
        K: common_vendor.o(goRefund, "07")
      } : {}, {
        L: common_vendor.t(bottomPrimaryAction.value.label),
        M: common_vendor.n(bottomPrimaryAction.value.variant),
        N: common_vendor.o(handleBottomPrimaryAction, "a9"),
        O: focusTarget.value === "receive" ? 1 : ""
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-5511cfa9"]]);
wx.createPage(MiniProgramPage);
