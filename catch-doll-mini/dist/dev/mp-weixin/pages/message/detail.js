"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "detail",
  setup(__props) {
    const messageId = common_vendor.ref(null);
    const message = common_vendor.ref(normalizeMessage());
    const loading = common_vendor.ref(false);
    const errorMessage = common_vendor.ref("");
    const typeMeta = {
      1: { name: "系统通知" },
      2: { name: "订单通知" },
      3: { name: "售后通知" },
      4: { name: "活动通知" }
    };
    const linkTypeText = {
      1: "订单详情",
      2: "售后进度",
      3: "商品详情",
      4: "优惠券权益",
      5: "活动专区"
    };
    const canOpenLink = common_vendor.computed(() => {
      return Boolean(message.value.linkId && [1, 2, 3, 4, 5].includes(Number(message.value.linkType)));
    });
    const linkDesc = common_vendor.computed(() => {
      if (!message.value.linkType || !message.value.linkId) return "这是一条纯文本通知，可在当前页面查看完整内容。";
      return `${linkTypeText[message.value.linkType] || "关联业务"}：${message.value.linkId}`;
    });
    function normalizeMessage(raw = {}) {
      const type = typeMeta[Number(raw.messageType)] || typeMeta[1];
      const isRead = raw.isRead === true || raw.isRead === 1 || raw.isRead === "1";
      return {
        ...raw,
        id: raw.id,
        title: raw.title || "未知消息",
        content: raw.content || "暂无内容",
        isRead,
        messageType: Number(raw.messageType || 1),
        typeName: type.name,
        linkType: Number(raw.linkType || 0),
        linkId: raw.linkId,
        createTimeText: formatTime(raw.createTime)
      };
    }
    async function loadDetail() {
      if (!utils_api.requireLogin()) return;
      loading.value = true;
      errorMessage.value = "";
      try {
        const data = await utils_api.api.messageDetail(messageId.value);
        message.value = normalizeMessage(data);
        if (!message.value.isRead) {
          await utils_api.api.markMessageRead(messageId.value);
          message.value.isRead = true;
        }
      } catch (error) {
        errorMessage.value = (error == null ? void 0 : error.message) || "消息详情暂时无法查看";
      } finally {
        loading.value = false;
      }
    }
    function openBusinessLink() {
      const linkType = Number(message.value.linkType);
      const linkId = message.value.linkId;
      if (linkType === 1) {
        common_vendor.index.navigateTo({ url: `/pages/order/detail?id=${linkId}` });
        return;
      }
      if (linkType === 2) {
        common_vendor.index.navigateTo({ url: `/pages/order/list?status=5&relatedId=${linkId}` });
        return;
      }
      if (linkType === 3) {
        common_vendor.index.navigateTo({ url: `/pages/goods/detail?id=${linkId}` });
        return;
      }
      if (linkType === 4) {
        common_vendor.index.switchTab({ url: "/pages/index/index" });
        common_vendor.index.showToast({ title: "请在首页优惠券模块查看权益", icon: "none" });
        return;
      }
      if (linkType === 5) {
        common_vendor.index.switchTab({ url: "/pages/index/index" });
        common_vendor.index.showToast({ title: "请在首页活动专区查看", icon: "none" });
        return;
      }
      showUnavailable();
    }
    function showUnavailable() {
      common_vendor.index.showToast({ title: "关联内容暂不可查看", icon: "none" });
    }
    function formatTime(value) {
      if (!value) return "时间待同步";
      const normalized = String(value).replace("T", " ");
      return normalized.length > 16 ? normalized.slice(0, 16) : normalized;
    }
    common_vendor.onLoad((options) => {
      messageId.value = options.id;
      loadDetail();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: loading.value
      }, loading.value ? {} : errorMessage.value ? {
        c: common_vendor.t(errorMessage.value),
        d: common_vendor.o(loadDetail, "89")
      } : common_vendor.e({
        e: common_vendor.t(message.value.typeName),
        f: common_vendor.t(message.value.isRead ? "已读" : "未读"),
        g: common_vendor.t(message.value.title),
        h: common_vendor.t(message.value.createTimeText),
        i: common_vendor.t(message.value.content),
        j: common_vendor.t(linkDesc.value),
        k: canOpenLink.value
      }, canOpenLink.value ? {
        l: common_vendor.o(openBusinessLink, "a6")
      } : {
        m: common_vendor.o(showUnavailable, "c8")
      }), {
        b: errorMessage.value
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-44b7685a"]]);
wx.createPage(MiniProgramPage);
