"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "mine",
  setup(__props) {
    const token = common_vendor.ref("");
    const userInfo = common_vendor.ref({});
    const messageUnreadCount = common_vendor.ref(null);
    const isLoggedIn = common_vendor.computed(() => Boolean(token.value));
    const avatarUrl = common_vendor.computed(() => userInfo.value.avatar || userInfo.value.avatarUrl || "");
    const displayName = common_vendor.computed(() => {
      if (!isLoggedIn.value) return "登录后查看订单与权益";
      return userInfo.value.nickname || userInfo.value.nickName || userInfo.value.username || userInfo.value.name || maskPhone(userInfo.value.phone) || "已登录用户";
    });
    const accountDesc = common_vendor.computed(() => {
      if (!isLoggedIn.value) return "统一管理订单、地址、购物车和售后服务";
      if (userInfo.value.phone) return maskPhone(userInfo.value.phone);
      if (userInfo.value.id || userInfo.value.userId) return `ID: ${userInfo.value.id || userInfo.value.userId}`;
      return "账号资料已同步";
    });
    const orderEntries = [
      { label: "待付款", url: "/pages/order/list?status=0", icon: "付" },
      { label: "待发货", url: "/pages/order/list?status=1", icon: "发" },
      { label: "待收货", url: "/pages/order/list?status=2", icon: "收" },
      { label: "售后", url: "/pages/order/list?status=5", icon: "退" }
    ];
    const messageUnreadText = common_vendor.computed(() => {
      if (!isLoggedIn.value || !messageUnreadCount.value) return "";
      return messageUnreadCount.value > 99 ? "99+" : String(messageUnreadCount.value);
    });
    const assetEntries = common_vendor.computed(() => [
      { label: "优惠券", value: "--", action: () => showComingSoon("优惠券") },
      { label: "积分", value: "--", action: () => showComingSoon("积分") },
      { label: "消息", value: messageUnreadText.value || "--", badge: messageUnreadText.value, action: () => goMessageCenter() }
    ]);
    const serviceEntries = [
      {
        label: "收货地址",
        desc: "管理常用收货信息",
        icon: "址",
        action: () => goAddress()
      },
      {
        label: "购物车",
        desc: "查看已选商品并结算",
        icon: "车",
        action: () => goCart()
      },
      {
        label: "售后/退款",
        desc: "查看售后进度并从订单发起申请",
        icon: "售",
        action: () => goRefund()
      },
      {
        label: "客服",
        desc: "功能建设中，可先通过订单售后反馈问题",
        icon: "客",
        disabled: true,
        action: () => showComingSoon("客服")
      }
    ];
    function loadUserState() {
      token.value = common_vendor.index.getStorageSync("token") || "";
      userInfo.value = common_vendor.index.getStorageSync("userInfo") || {};
      loadMessageUnreadCount();
    }
    async function loadMessageUnreadCount() {
      var _a;
      messageUnreadCount.value = null;
      if (!isLoggedIn.value) return;
      try {
        const data = await utils_api.api.messageList({ page: 1, size: 1, isRead: 0 });
        const total = Number((data == null ? void 0 : data.total) ?? (data == null ? void 0 : data.totalCount) ?? (data == null ? void 0 : data.count) ?? ((_a = data == null ? void 0 : data.records) == null ? void 0 : _a.length) ?? 0);
        messageUnreadCount.value = total > 0 ? total : 0;
      } catch (error) {
        messageUnreadCount.value = null;
      }
    }
    function maskPhone(phone) {
      const value = String(phone || "");
      if (value.length < 7) return value;
      return `${value.slice(0, 3)}****${value.slice(-4)}`;
    }
    function requireAccount() {
      if (isLoggedIn.value) return true;
      common_vendor.index.showToast({ title: "请先登录", icon: "none" });
      setTimeout(() => {
        common_vendor.index.navigateTo({ url: "/pages/login/login" });
      }, 300);
      return false;
    }
    function goLogin() {
      common_vendor.index.navigateTo({ url: "/pages/login/login" });
    }
    function handleProfileTap() {
      if (!isLoggedIn.value) {
        goLogin();
        return;
      }
      common_vendor.index.showToast({ title: "账号资料功能建设中", icon: "none" });
    }
    function goOrder(url = "/pages/order/list") {
      if (!requireAccount()) return;
      common_vendor.index.navigateTo({ url });
    }
    function goAddress() {
      if (!requireAccount()) return;
      common_vendor.index.navigateTo({ url: "/pages/address/list" });
    }
    function goCart() {
      if (!requireAccount()) return;
      common_vendor.index.switchTab({ url: "/pages/cart/cart" });
    }
    function goRefund() {
      if (!requireAccount()) return;
      common_vendor.index.navigateTo({ url: "/pages/order/list?status=5" });
    }
    function goMessageCenter() {
      if (!requireAccount()) return;
      common_vendor.index.navigateTo({ url: "/pages/message/list" });
    }
    function showComingSoon(name) {
      if (!requireAccount()) return;
      common_vendor.index.showToast({ title: `${name}功能建设中`, icon: "none" });
    }
    common_vendor.onShow(loadUserState);
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: avatarUrl.value
      }, avatarUrl.value ? {
        b: avatarUrl.value
      } : {}, {
        c: common_vendor.t(displayName.value),
        d: common_vendor.t(accountDesc.value),
        e: isLoggedIn.value
      }, isLoggedIn.value ? {} : {}, {
        f: !isLoggedIn.value
      }, !isLoggedIn.value ? {
        g: common_vendor.o(goLogin, "05")
      } : {}, {
        h: common_vendor.o(handleProfileTap, "ff"),
        i: common_vendor.o(($event) => goOrder("/pages/order/list"), "42"),
        j: common_vendor.f(orderEntries, (item, k0, i0) => {
          return {
            a: common_vendor.t(item.icon),
            b: common_vendor.t(item.label),
            c: item.label,
            d: common_vendor.o(($event) => goOrder(item.url), item.label)
          };
        }),
        k: common_vendor.f(assetEntries.value, (item, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(item.value),
            b: item.badge
          }, item.badge ? {
            c: common_vendor.t(item.badge)
          } : {}, {
            d: common_vendor.t(item.label),
            e: item.label,
            f: common_vendor.o(item.action, item.label)
          });
        }),
        l: common_vendor.f(serviceEntries, (item, k0, i0) => {
          return {
            a: common_vendor.t(item.icon),
            b: common_vendor.t(item.label),
            c: common_vendor.t(item.desc),
            d: common_vendor.t(item.disabled ? "建设中" : ">"),
            e: item.label,
            f: item.disabled ? 1 : "",
            g: common_vendor.o(item.action, item.label)
          };
        })
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-d41d38da"]]);
wx.createPage(MiniProgramPage);
