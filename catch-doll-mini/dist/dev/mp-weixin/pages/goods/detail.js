"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "detail",
  setup(__props) {
    const goods = common_vendor.ref({});
    const quantity = common_vendor.ref(1);
    const mediaCurrent = common_vendor.ref(0);
    const actionLoading = common_vendor.ref(false);
    const recommendList = common_vendor.ref([]);
    const selectedSku = common_vendor.ref(null);
    const goodsTitle = common_vendor.computed(() => goods.value.goodsName || goods.value.name || "商品详情");
    const displayPrice = common_vendor.computed(() => {
      var _a, _b;
      return ((_a = selectedSku.value) == null ? void 0 : _a.price) ?? ((_b = selectedSku.value) == null ? void 0 : _b.salePrice) ?? goods.value.price ?? goods.value.salePrice ?? 0;
    });
    const rawStock = common_vendor.computed(() => {
      var _a, _b;
      return ((_a = selectedSku.value) == null ? void 0 : _a.stock) ?? ((_b = selectedSku.value) == null ? void 0 : _b.inventory) ?? goods.value.stock ?? goods.value.inventory;
    });
    const isValidPrice = common_vendor.computed(() => Number(displayPrice.value) > 0);
    const maxQuantity = common_vendor.computed(() => {
      const stock = Number(rawStock.value);
      return Number.isFinite(stock) && stock >= 0 ? stock : null;
    });
    const isOffShelf = common_vendor.computed(() => {
      const status = goods.value.status ?? goods.value.shelfStatus;
      return [0, "0", "off", "OFF", "disabled", "DISABLED", "下架"].includes(status);
    });
    const isSoldOut = common_vendor.computed(() => isOffShelf.value || maxQuantity.value === 0);
    const skuList = common_vendor.computed(() => normalizeSkuList(goods.value.skuList || goods.value.skus || goods.value.specs));
    const requiresSku = common_vendor.computed(() => skuList.value.length > 1);
    const canPurchase = common_vendor.computed(() => !isSoldOut.value && !!goods.value.id && quantity.value >= 1 && (!requiresSku.value || !!selectedSku.value));
    const canIncreaseQuantity = common_vendor.computed(() => maxQuantity.value === null || quantity.value < maxQuantity.value);
    const stockHint = common_vendor.computed(() => {
      if (isOffShelf.value) return "商品已下架";
      if (maxQuantity.value === 0) return "暂时缺货";
      if (maxQuantity.value === null) return "库存以下单确认为准";
      if (maxQuantity.value <= 3) return `库存紧张，仅剩 ${maxQuantity.value} 件`;
      return `库存 ${maxQuantity.value} 件`;
    });
    const freightText = common_vendor.computed(() => {
      if (goods.value.freightType === 3) return "运费待商家确认";
      const amount = goods.value.fixedFreightAmount ?? goods.value.freight;
      return amount === void 0 || amount === null ? "运费以订单确认为准" : `运费 ￥${amount}`;
    });
    const buyButtonText = common_vendor.computed(() => {
      if (isOffShelf.value) return "已下架";
      if (maxQuantity.value === 0) return "暂时缺货";
      if (goods.value.freightType === 3) return "确认运费后购买";
      return "立即购买";
    });
    const servicePromises = common_vendor.computed(() => {
      const promises = [
        { label: "运费", value: freightText.value },
        { label: "售后", value: goods.value.afterSalePolicy || "支持售后申请" }
      ];
      if (goods.value.supportPublicTransfer) {
        promises.push({ label: "支付", value: "支持对公转账" });
      }
      if (goods.value.certificationLabel) {
        promises.push({ label: "认证", value: goods.value.certificationLabel });
      }
      return promises;
    });
    const skuText = common_vendor.computed(() => {
      if (selectedSku.value) return selectedSku.value.specName || selectedSku.value.skuName || selectedSku.value.name || "已选规格";
      if (goods.value.skuText) return goods.value.skuText;
      if (goods.value.specName) return goods.value.specName;
      return requiresSku.value ? "请选择商品规格" : "默认规格";
    });
    const imageUrls = common_vendor.computed(() => normalizeImages(goods.value.images || goods.value.imageList || goods.value.coverImage));
    const videoUrl = common_vendor.computed(() => utils_api.resolveAssetUrl(goods.value.videoUrl || goods.value.inspectionVideoUrl || ""));
    const hasVideo = common_vendor.computed(() => !!videoUrl.value);
    const mediaList = common_vendor.computed(() => {
      const images = imageUrls.value.map((url) => ({ type: "image", url }));
      if (hasVideo.value) return [{ type: "video", url: videoUrl.value }, ...images];
      return images.length ? images : [{ type: "image", url: "" }];
    });
    const imageCount = common_vendor.computed(() => mediaList.value.length);
    const cover = common_vendor.computed(() => imageUrls.value[0] || "");
    function normalizeImages(images) {
      if (Array.isArray(images)) {
        return images.map((item) => utils_api.resolveAssetUrl(item.url || item)).filter(Boolean);
      }
      return String(images || "").split(",").map((item) => utils_api.resolveAssetUrl(item.trim())).filter(Boolean);
    }
    function normalizeSkuList(list) {
      if (!Array.isArray(list)) return [];
      return list.filter(Boolean);
    }
    function selectSku(sku) {
      const stock = Number(sku.stock ?? sku.inventory ?? 0);
      if (Number.isFinite(stock) && stock === 0) {
        common_vendor.index.showToast({ title: "该规格暂时缺货", icon: "none" });
        return;
      }
      selectedSku.value = sku;
      quantity.value = clampQuantity(quantity.value);
    }
    function getGoodsCover(item) {
      const images = normalizeImages(item.images || item.imageList || item.coverImage || item.goodsImage);
      return images[0] || "";
    }
    function clampQuantity(value) {
      const next = Number.parseInt(value, 10);
      let normalized = Number.isFinite(next) && next > 0 ? next : 1;
      if (maxQuantity.value !== null) {
        normalized = Math.min(normalized, Math.max(maxQuantity.value, 1));
      }
      return normalized;
    }
    function normalizeQuantity() {
      quantity.value = clampQuantity(quantity.value);
    }
    function onQuantityInput(event) {
      var _a;
      quantity.value = clampQuantity((_a = event.detail) == null ? void 0 : _a.value);
    }
    function decreaseQuantity() {
      if (quantity.value <= 1) return;
      quantity.value -= 1;
    }
    function increaseQuantity() {
      if (!canIncreaseQuantity.value) {
        common_vendor.index.showToast({ title: "库存不足", icon: "none" });
        return;
      }
      quantity.value += 1;
    }
    function validatePurchase() {
      normalizeQuantity();
      if (!goods.value.id) {
        common_vendor.index.showToast({ title: "商品信息异常", icon: "none" });
        return false;
      }
      if (!goodsTitle.value || goodsTitle.value === "商品详情") {
        common_vendor.index.showToast({ title: "商品名称异常", icon: "none" });
        return false;
      }
      if (!isValidPrice.value) {
        common_vendor.index.showToast({ title: "商品价格异常", icon: "none" });
        return false;
      }
      if (requiresSku.value && !selectedSku.value) {
        common_vendor.index.showToast({ title: "请选择商品规格", icon: "none" });
        return false;
      }
      if (isSoldOut.value) {
        common_vendor.index.showToast({ title: stockHint.value, icon: "none" });
        return false;
      }
      if (maxQuantity.value !== null && quantity.value > maxQuantity.value) {
        common_vendor.index.showToast({ title: "库存不足，请调整数量", icon: "none" });
        return false;
      }
      return true;
    }
    async function addToCart() {
      var _a, _b;
      if (!validatePurchase()) return;
      if (!utils_api.requireLogin()) return;
      actionLoading.value = true;
      try {
        await utils_api.api.addCart({ goodsId: goods.value.id, skuId: ((_a = selectedSku.value) == null ? void 0 : _a.id) || ((_b = selectedSku.value) == null ? void 0 : _b.skuId) || goods.value.skuId, quantity: quantity.value });
        common_vendor.index.showToast({ title: "已加入购物车", icon: "success" });
      } finally {
        actionLoading.value = false;
      }
    }
    async function buyNow() {
      var _a, _b;
      if (!validatePurchase()) return;
      if (!utils_api.requireLogin()) return;
      common_vendor.index.setStorageSync("checkoutDraft", {
        source: "buyNow",
        payType: goods.value.supportPublicTransfer ? 3 : 1,
        buyerUserType: goods.value.supportPublicTransfer ? 2 : 1,
        enterpriseInvoiceFlag: goods.value.supportPublicTransfer ? 1 : 0,
        items: [{
          goodsId: goods.value.id,
          shopId: goods.value.shopId,
          goodsName: goodsTitle.value,
          goodsImage: cover.value,
          price: displayPrice.value,
          quantity: quantity.value,
          skuId: ((_a = selectedSku.value) == null ? void 0 : _a.id) || ((_b = selectedSku.value) == null ? void 0 : _b.skuId) || goods.value.skuId,
          skuText: skuText.value,
          freightType: goods.value.freightType,
          fixedFreightAmount: goods.value.fixedFreightAmount ?? goods.value.freight
        }]
      });
      common_vendor.index.navigateTo({ url: "/pages/order/confirm?source=buyNow" });
    }
    function onMediaChange(event) {
      mediaCurrent.value = event.detail.current || 0;
    }
    function previewImage(index) {
      const urls = imageUrls.value;
      if (!urls.length) return;
      const current = hasVideo.value ? Math.max(index - 1, 0) : index;
      common_vendor.index.previewImage({ urls, current: urls[current] || urls[0] });
    }
    function onVideoError() {
      common_vendor.index.showToast({ title: "视频暂不可播放", icon: "none" });
      mediaCurrent.value = hasVideo.value && imageUrls.value.length ? 1 : 0;
    }
    function goCart() {
      common_vendor.index.switchTab({ url: "/pages/cart/cart" });
    }
    function contactService() {
      common_vendor.index.showToast({ title: "客服功能建设中", icon: "none" });
    }
    function openRecommend(item) {
      if (!item.id) return;
      common_vendor.index.navigateTo({ url: `/pages/goods/detail?id=${item.id}` });
    }
    async function loadRecommendations() {
      try {
        const params = {
          categoryId: goods.value.recommendCategoryId || goods.value.categoryId,
          pageNum: 1,
          pageSize: 6
        };
        const result = await utils_api.api.goodsList(params);
        const list = Array.isArray(result) ? result : (result == null ? void 0 : result.records) || (result == null ? void 0 : result.list) || (result == null ? void 0 : result.rows) || [];
        recommendList.value = list.filter((item) => item.id && item.id !== goods.value.id).slice(0, 4);
      } catch (error) {
        recommendList.value = [];
      }
    }
    common_vendor.onLoad(async (options) => {
      goods.value = await utils_api.api.goodsDetail(options.id);
      if (skuList.value.length === 1) selectedSku.value = skuList.value[0];
      quantity.value = clampQuantity(quantity.value);
      await loadRecommendations();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.f(mediaList.value, (media, index, i0) => {
          return common_vendor.e({
            a: media.type === "video"
          }, media.type === "video" ? {
            b: media.url,
            c: cover.value,
            d: common_vendor.o(onVideoError, `${media.type}-${index}`)
          } : media.url ? {
            f: media.url,
            g: common_vendor.o(($event) => previewImage(index), `${media.type}-${index}`)
          } : {}, {
            e: media.url,
            h: `${media.type}-${index}`
          });
        }),
        b: mediaCurrent.value,
        c: common_vendor.o(onMediaChange, "37"),
        d: hasVideo.value
      }, hasVideo.value ? {} : {}, {
        e: imageCount.value > 1
      }, imageCount.value > 1 ? {
        f: common_vendor.t(mediaCurrent.value + 1),
        g: common_vendor.t(mediaList.value.length)
      } : {}, {
        h: common_vendor.t(displayPrice.value),
        i: common_vendor.t(stockHint.value),
        j: isSoldOut.value ? 1 : "",
        k: common_vendor.t(goodsTitle.value),
        l: goods.value.summary || goods.value.sellingPoint
      }, goods.value.summary || goods.value.sellingPoint ? {
        m: common_vendor.t(goods.value.summary || goods.value.sellingPoint)
      } : {}, {
        n: goods.value.supportPublicTransfer
      }, goods.value.supportPublicTransfer ? {} : {}, {
        o: goods.value.certificationLabel
      }, goods.value.certificationLabel ? {
        p: common_vendor.t(goods.value.certificationLabel)
      } : {}, {
        q: common_vendor.t(freightText.value),
        r: goods.value.freightType === 3 ? 1 : "",
        s: common_vendor.f(servicePromises.value, (promise, k0, i0) => {
          return {
            a: common_vendor.t(promise.label),
            b: common_vendor.t(promise.value),
            c: promise.label
          };
        }),
        t: common_vendor.t(stockHint.value),
        v: quantity.value <= 1 || !canPurchase.value,
        w: common_vendor.o(decreaseQuantity, "39"),
        x: quantity.value,
        y: !canPurchase.value,
        z: common_vendor.o(onQuantityInput, "da"),
        A: common_vendor.o(normalizeQuantity, "80"),
        B: !canIncreaseQuantity.value || !canPurchase.value,
        C: common_vendor.o(increaseQuantity, "df"),
        D: skuList.value.length
      }, skuList.value.length ? {
        E: common_vendor.f(skuList.value, (sku, k0, i0) => {
          var _a, _b;
          return {
            a: common_vendor.t(sku.specName || sku.skuName || sku.name || "默认规格"),
            b: sku.id || sku.skuId || sku.specName,
            c: ((_a = selectedSku.value) == null ? void 0 : _a.id) === sku.id || ((_b = selectedSku.value) == null ? void 0 : _b.skuId) === sku.skuId ? 1 : "",
            d: Number(sku.stock ?? sku.inventory ?? 0) === 0 ? 1 : "",
            e: common_vendor.o(($event) => selectSku(sku), sku.id || sku.skuId || sku.specName)
          };
        })
      } : {}, {
        F: common_vendor.t(skuText.value),
        G: common_vendor.t(goods.value.description || goods.value.detail || "商品详情持续完善中，下单前可咨询客服确认设备成色与交付说明。"),
        H: recommendList.value.length
      }, recommendList.value.length ? {
        I: common_vendor.f(recommendList.value, (item, k0, i0) => {
          return {
            a: getGoodsCover(item),
            b: common_vendor.t(item.goodsName || item.name),
            c: common_vendor.t(item.price || 0),
            d: item.id,
            e: common_vendor.o(($event) => openRecommend(item), item.id)
          };
        })
      } : {}, {
        J: common_vendor.o(goCart, "40"),
        K: common_vendor.o(contactService, "7b"),
        L: !canPurchase.value ? 1 : "",
        M: !canPurchase.value || actionLoading.value,
        N: common_vendor.o(addToCart, "db"),
        O: common_vendor.t(buyButtonText.value),
        P: !canPurchase.value ? 1 : "",
        Q: !canPurchase.value || actionLoading.value,
        R: common_vendor.o(buyNow, "e1")
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-1f4ccafb"]]);
wx.createPage(MiniProgramPage);
