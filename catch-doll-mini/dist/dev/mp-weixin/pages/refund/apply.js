"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "apply",
  setup(__props) {
    const form = common_vendor.reactive({ orderId: null, refundType: 1, refundAmount: "", refundReason: "", refundDesc: "", images: "" });
    const submit = async () => {
      if (!utils_api.requireLogin()) return;
      await utils_api.api.applyRefund({ ...form, refundAmount: Number(form.refundAmount) });
      common_vendor.index.showToast({ title: "售后已提交", icon: "success" });
      setTimeout(() => common_vendor.index.navigateBack(), 300);
    };
    common_vendor.onLoad((options) => {
      form.orderId = Number(options.orderId);
      form.refundAmount = options.amount || "";
    });
    return (_ctx, _cache) => {
      return {
        a: form.refundAmount,
        b: common_vendor.o(($event) => form.refundAmount = $event.detail.value, "f7"),
        c: form.refundReason,
        d: common_vendor.o(($event) => form.refundReason = $event.detail.value, "91"),
        e: form.refundDesc,
        f: common_vendor.o(($event) => form.refundDesc = $event.detail.value, "cd"),
        g: form.images,
        h: common_vendor.o(($event) => form.images = $event.detail.value, "8e"),
        i: common_vendor.o(submit, "46")
      };
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-97a570ac"]]);
wx.createPage(MiniProgramPage);
