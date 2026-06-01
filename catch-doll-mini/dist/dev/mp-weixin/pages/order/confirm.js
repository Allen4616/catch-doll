"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "confirm",
  setup(__props) {
    const draft = common_vendor.ref(null);
    const address = common_vendor.ref(null);
    const items = common_vendor.ref([]);
    const payType = common_vendor.ref(1);
    const buyerRemark = common_vendor.ref("");
    const submitError = common_vendor.ref("");
    const availableCoupons = common_vendor.ref([]);
    const selectedCoupon = common_vendor.ref(null);
    const submitting = common_vendor.ref(false);
    const total = common_vendor.computed(() => items.value.reduce((sum, item) => sum + Number(item.price || 0) * Number(item.quantity || 1), 0).toFixed(2));
    const pendingFreight = common_vendor.computed(() => items.value.some((item) => Number(item.freightType) === 3 || item.pendingFreight));
    const freightAmount = common_vendor.computed(() => {
      if (pendingFreight.value) return "0.00";
      return items.value.reduce((sum, item) => {
        const freight = Number(item.freightAmount ?? item.fixedFreightAmount ?? item.freight ?? 0);
        return sum + freight;
      }, 0).toFixed(2);
    });
    const noCouponSelected = common_vendor.computed(() => !selectedCoupon.value);
    const fullAddress = common_vendor.computed(() => address.value ? `${address.value.province || ""}${address.value.city || ""}${address.value.district || ""}${address.value.detailAddress || ""}` : "");
    const shopCount = common_vendor.computed(() => new Set(items.value.map((item) => item.shopId || "default")).size);
    const isSplitOrder = common_vendor.computed(() => shopCount.value > 1);
    const canUseCoupon = common_vendor.computed(() => !isSplitOrder.value);
    const effectiveDiscountAmount = common_vendor.computed(() => canUseCoupon.value && selectedCoupon.value ? getCouponDiscount(selectedCoupon.value, total.value) : 0);
    const discountAmount = common_vendor.computed(() => effectiveDiscountAmount.value.toFixed(2));
    const payableAmount = common_vendor.computed(() => (Number(total.value) - Number(effectiveDiscountAmount.value) + Number(freightAmount.value)).toFixed(2));
    const payTypeText = common_vendor.computed(() => payType.value === 3 ? "对公转账" : "微信支付");
    const lineAmount = (item) => (Number(item.price || 0) * Number(item.quantity || 1)).toFixed(2);
    const normalizeAddressList = (data) => {
      if (Array.isArray(data)) return data;
      return (data == null ? void 0 : data.list) || (data == null ? void 0 : data.records) || [];
    };
    const getCouponDiscount = (coupon, orderAmount) => {
      const amount = Number(orderAmount || 0);
      const value = Number((coupon == null ? void 0 : coupon.couponValue) || 0);
      if (Number(coupon == null ? void 0 : coupon.couponType) === 2) {
        return Math.min(amount, Math.max(0, amount - amount * (value / 10)));
      }
      return Math.min(amount, Math.max(0, value));
    };
    const loadAvailableCoupons = async () => {
      try {
        availableCoupons.value = await utils_api.api.getAvailableCoupons(total.value);
        selectedCoupon.value = canUseCoupon.value ? availableCoupons.value[0] || null : null;
      } catch (e) {
        availableCoupons.value = [];
        selectedCoupon.value = null;
      }
    };
    const loadDraft = () => {
      const value = common_vendor.index.getStorageSync("checkoutDraft");
      if (!value || !Array.isArray(value.items) || !value.items.length) {
        common_vendor.index.showToast({ title: "请先选择商品", icon: "none" });
        setTimeout(() => common_vendor.index.navigateBack(), 300);
        return;
      }
      draft.value = value;
      items.value = value.items;
      payType.value = value.payType || 1;
      submitError.value = "";
      loadAvailableCoupons();
    };
    const loadAddress = async () => {
      const selected = common_vendor.index.getStorageSync("checkoutAddress");
      const data = await utils_api.api.addressList();
      const list = normalizeAddressList(data);
      if (selected == null ? void 0 : selected.id) {
        const latestSelected = list.find((item) => item.id === selected.id);
        if (latestSelected) {
          address.value = latestSelected;
          common_vendor.index.setStorageSync("checkoutAddress", latestSelected);
          return;
        }
        common_vendor.index.removeStorageSync("checkoutAddress");
      }
      address.value = list.find((item) => item.isDefault === 1) || list[0] || null;
    };
    const chooseAddress = () => {
      common_vendor.index.navigateTo({ url: "/pages/address/list?select=1&from=checkout" });
    };
    const selectPayType = (value) => {
      payType.value = value;
    };
    const selectCoupon = (coupon) => {
      if (!canUseCoupon.value) {
        selectedCoupon.value = null;
        common_vendor.index.showToast({ title: "跨店订单暂不使用优惠券", icon: "none" });
        return;
      }
      selectedCoupon.value = coupon;
    };
    const selectNoCoupon = () => {
      selectedCoupon.value = null;
    };
    const retrySubmit = () => {
      submitError.value = "";
      submitOrder();
    };
    const submitOrder = async () => {
      var _a;
      if (submitting.value) return;
      if (!utils_api.requireLogin()) return;
      if (!address.value) {
        chooseAddress();
        return;
      }
      submitting.value = true;
      const groups = {};
      items.value.forEach((item) => {
        const key = item.shopId || "default";
        if (!groups[key]) groups[key] = [];
        groups[key].push(item);
      });
      try {
        submitError.value = "";
        const effectiveCouponId = canUseCoupon.value ? ((_a = selectedCoupon.value) == null ? void 0 : _a.id) || null : null;
        const tasks = Object.keys(groups).map((key) => {
          var _a2, _b, _c;
          const groupItems = groups[key];
          return utils_api.api.createOrder({
            address: address.value,
            items: groupItems.map((item) => ({ goodsId: item.goodsId, quantity: item.quantity })),
            cartItemIds: ((_a2 = draft.value) == null ? void 0 : _a2.source) === "cart" ? groupItems.map((item) => item.id).filter(Boolean) : [],
            payType: payType.value,
            buyerUserType: ((_b = draft.value) == null ? void 0 : _b.buyerUserType) || 1,
            enterpriseInvoiceFlag: ((_c = draft.value) == null ? void 0 : _c.enterpriseInvoiceFlag) || 0,
            remark: buyerRemark.value,
            userCouponId: effectiveCouponId
          });
        });
        const orders = await Promise.all(tasks);
        common_vendor.index.removeStorageSync("checkoutDraft");
        common_vendor.index.removeStorageSync("checkoutAddress");
        common_vendor.index.showToast({ title: "订单已创建", icon: "success" });
        setTimeout(() => {
          var _a2;
          if (orders.length === 1 && ((_a2 = orders[0]) == null ? void 0 : _a2.id)) {
            common_vendor.index.redirectTo({ url: `/pages/order/detail?id=${orders[0].id}` });
            return;
          }
          common_vendor.index.redirectTo({ url: `/pages/order/list?status=${payType.value === 3 ? 8 : 0}` });
        }, 300);
      } catch (err) {
        submitError.value = (err == null ? void 0 : err.message) || "订单提交失败，请检查库存、地址或网络后重试";
      } finally {
        submitting.value = false;
      }
    };
    common_vendor.watch(isSplitOrder, (value) => {
      if (value) selectedCoupon.value = null;
    });
    common_vendor.onShow(() => {
      if (!utils_api.requireLogin()) return;
      loadDraft();
      loadAddress();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: address.value
      }, address.value ? {
        b: common_vendor.t(address.value.receiverName),
        c: common_vendor.t(address.value.receiverPhone),
        d: common_vendor.t(fullAddress.value)
      } : {}, {
        e: common_vendor.o(chooseAddress, "46"),
        f: isSplitOrder.value
      }, isSplitOrder.value ? {
        g: common_vendor.t(shopCount.value)
      } : {}, {
        h: common_vendor.f(items.value, (item, k0, i0) => {
          return {
            a: common_vendor.unref(utils_api.resolveAssetUrl)(item.goodsImage),
            b: common_vendor.t(item.goodsName),
            c: common_vendor.t(item.quantity),
            d: common_vendor.t(lineAmount(item)),
            e: item.goodsId
          };
        }),
        i: common_vendor.t(payTypeText.value),
        j: payType.value === 1 ? 1 : "",
        k: common_vendor.o(($event) => selectPayType(1), "c7"),
        l: payType.value === 3 ? 1 : "",
        m: common_vendor.o(($event) => selectPayType(3), "5c"),
        n: common_vendor.t(total.value),
        o: availableCoupons.value.length && canUseCoupon.value
      }, availableCoupons.value.length && canUseCoupon.value ? {
        p: noCouponSelected.value ? 1 : "",
        q: common_vendor.o(selectNoCoupon, "e4"),
        r: common_vendor.f(availableCoupons.value, (coupon, k0, i0) => {
          var _a;
          return {
            a: common_vendor.t(coupon.couponName),
            b: common_vendor.t(coupon.couponValue),
            c: coupon.id,
            d: ((_a = selectedCoupon.value) == null ? void 0 : _a.id) === coupon.id ? 1 : "",
            e: common_vendor.o(($event) => selectCoupon(coupon), coupon.id)
          };
        })
      } : {}, {
        s: isSplitOrder.value
      }, isSplitOrder.value ? {} : {}, {
        t: common_vendor.t(discountAmount.value),
        v: common_vendor.t(pendingFreight.value ? "待商家确认" : `¥${freightAmount.value}`),
        w: common_vendor.t(payableAmount.value),
        x: buyerRemark.value,
        y: common_vendor.o(($event) => buyerRemark.value = $event.detail.value, "18"),
        z: submitError.value
      }, submitError.value ? {
        A: common_vendor.t(submitError.value),
        B: common_vendor.o(retrySubmit, "a5")
      } : {}, {
        C: common_vendor.t(payableAmount.value),
        D: common_vendor.t(submitting.value ? "提交中" : address.value ? "提交订单" : "填写地址"),
        E: submitting.value ? 1 : "",
        F: submitting.value,
        G: common_vendor.o(submitOrder, "2e")
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-36cb8dad"]]);
wx.createPage(MiniProgramPage);
