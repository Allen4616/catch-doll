"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "cart",
  setup(__props) {
    const cartItems = common_vendor.ref([]);
    const selectedCartIds = common_vendor.ref([]);
    const updatingItemIds = common_vendor.ref([]);
    const deletingItemId = common_vendor.ref(null);
    const validItems = common_vendor.computed(() => cartItems.value.filter((item) => isItemSelectable(item)));
    const invalidItems = common_vendor.computed(() => cartItems.value.filter((item) => !isItemSelectable(item)));
    const selectedItems = common_vendor.computed(() => cartItems.value.filter((item) => selectedCartIds.value.includes(item.id) && isItemSelectable(item)));
    const allSelected = common_vendor.computed(() => validItems.value.length > 0 && validItems.value.every((item) => selectedCartIds.value.includes(item.id)));
    const total = common_vendor.computed(() => selectedItems.value.reduce((sum, item) => sum + Number(item.price || 0) * Number(item.quantity || 1), 0).toFixed(2));
    const loadCart = async () => {
      if (!utils_api.requireLogin()) return;
      const data = await utils_api.api.cartList();
      cartItems.value = data.records || data.list || data || [];
      selectedCartIds.value = validItems.value.map((item) => item.id);
    };
    const getItemStock = (item) => {
      const stock = item.stock ?? item.goodsStock ?? item.skuStock;
      if (stock === void 0 || stock === null || stock === "") return null;
      const value = Number(stock);
      return Number.isFinite(value) ? value : null;
    };
    const getItemImage = (item) => item.goodsImage || item.goodsCover || item.coverImage || "/static/logo.png";
    const formatAmount = (value) => Number(value || 0).toFixed(2);
    const isShelfOn = (item) => {
      const status = item.status ?? item.goodsStatus ?? item.shelfStatus;
      if (status === void 0 || status === null || status === "") return true;
      if (typeof status === "string") {
        return !["0", "2", "OFF", "OFF_SHELF", "SOLD_OUT", "DISABLED", "INVALID", "offline", "sold_out"].includes(status);
      }
      return ![0, 2, false].includes(status);
    };
    const getInvalidReason = (item) => {
      if (!item.id || !item.goodsId) return "失效";
      if (!isShelfOn(item)) return "已失效";
      const price = Number(item.price);
      if (!Number.isFinite(price) || price <= 0) return "价格异常";
      const quantity = Number(item.quantity || 1);
      if (quantity < 1) return "数量异常";
      const stock = getItemStock(item);
      if (stock !== null && stock <= 0) return "售罄";
      if (stock !== null && quantity > stock) return "库存不足";
      return "";
    };
    const isItemSelectable = (item) => !getInvalidReason(item);
    const canEditQuantity = (item) => {
      const reason = getInvalidReason(item);
      return !reason || reason === "库存不足";
    };
    const isUpdating = (id) => updatingItemIds.value.includes(id);
    const isReachStockLimit = (item) => {
      const stock = getItemStock(item);
      return stock !== null && Number(item.quantity || 1) >= stock;
    };
    const showToast = (title) => {
      common_vendor.index.showToast({ title, icon: "none" });
    };
    const showConfirm = (options) => new Promise((resolve) => {
      common_vendor.index.showModal({
        ...options,
        success: (res) => resolve(Boolean(res.confirm)),
        fail: () => resolve(false)
      });
    });
    const changeQuantity = async (item, delta) => {
      if (!canEditQuantity(item)) {
        showToast(getInvalidReason(item) || "商品不可结算");
        return;
      }
      if (isUpdating(item.id)) return;
      const currentQuantity = Number(item.quantity || 1);
      const nextQuantity = currentQuantity + delta;
      if (nextQuantity < 1) {
        showToast("至少购买 1 件");
        return;
      }
      const stock = getItemStock(item);
      if (stock !== null && nextQuantity > stock) {
        showToast("库存不足");
        return;
      }
      updatingItemIds.value = updatingItemIds.value.concat(item.id);
      try {
        await utils_api.api.updateCart({ id: item.id, quantity: nextQuantity });
        cartItems.value = cartItems.value.map((cartItem) => cartItem.id === item.id ? { ...cartItem, quantity: nextQuantity } : cartItem);
        selectedCartIds.value = selectedCartIds.value.filter((id) => validItems.value.some((validItem) => validItem.id === id));
      } catch (error) {
        showToast("数量更新失败，请重试");
      } finally {
        updatingItemIds.value = updatingItemIds.value.filter((id) => id !== item.id);
      }
    };
    const remove = async (id) => {
      if (deletingItemId.value) return;
      const confirmed = await showConfirm({
        title: "删除商品",
        content: "确定从购物车移除该商品吗？",
        confirmText: "删除",
        confirmColor: "#F04438"
      });
      if (!confirmed) return;
      deletingItemId.value = id;
      try {
        await utils_api.api.deleteCart(id);
        cartItems.value = cartItems.value.filter((item) => item.id !== id);
        selectedCartIds.value = selectedCartIds.value.filter((itemId) => itemId !== id);
      } catch (error) {
        showToast("删除失败，请重试");
      } finally {
        deletingItemId.value = null;
      }
    };
    const goCategory = () => {
      common_vendor.index.switchTab({ url: "/pages/category/category" });
    };
    const goHome = () => {
      common_vendor.index.switchTab({ url: "/pages/index/index" });
    };
    const toggleSelect = (item) => {
      if (!isItemSelectable(item)) {
        showToast(getInvalidReason(item) || "商品不可结算");
        return;
      }
      selectedCartIds.value = selectedCartIds.value.includes(item.id) ? selectedCartIds.value.filter((id) => id !== item.id) : selectedCartIds.value.concat(item.id);
    };
    const toggleSelectAll = () => {
      selectedCartIds.value = allSelected.value ? [] : validItems.value.map((item) => item.id);
    };
    const checkout = () => {
      if (!utils_api.requireLogin()) return;
      if (!selectedItems.value.length) {
        common_vendor.index.showToast({ title: "请先选择商品", icon: "none" });
        return;
      }
      common_vendor.index.setStorageSync("checkoutDraft", {
        source: "cart",
        payType: 1,
        buyerUserType: 1,
        enterpriseInvoiceFlag: 0,
        items: selectedItems.value.map((item) => ({
          id: item.id,
          goodsId: item.goodsId,
          shopId: item.shopId,
          goodsName: item.goodsName,
          goodsImage: item.goodsCover || item.goodsImage,
          price: item.price,
          quantity: item.quantity,
          skuId: item.skuId,
          skuText: item.skuText || item.specText,
          freightType: item.freightType,
          fixedFreightAmount: item.fixedFreightAmount ?? item.freight
        })),
        cartItemIds: selectedItems.value.map((item) => item.id)
      });
      common_vendor.index.navigateTo({ url: "/pages/order/confirm?source=cart" });
    };
    common_vendor.onLoad(async (options) => {
      if (options.goodsId && utils_api.requireLogin()) {
        await utils_api.api.addCart({ goodsId: Number(options.goodsId), quantity: 1 });
      }
    });
    common_vendor.onShow(loadCart);
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: cartItems.value.length
      }, cartItems.value.length ? common_vendor.e({
        b: common_vendor.t(allSelected.value ? "✓" : ""),
        c: allSelected.value ? 1 : "",
        d: common_vendor.t(allSelected.value ? "取消全选" : "全选"),
        e: common_vendor.o(toggleSelectAll, "6d"),
        f: common_vendor.t(selectedItems.value.length),
        g: invalidItems.value.length
      }, invalidItems.value.length ? {
        h: common_vendor.t(invalidItems.value.length)
      } : {}, {
        i: common_vendor.f(cartItems.value, (item, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(selectedCartIds.value.includes(item.id) ? "✓" : ""),
            b: selectedCartIds.value.includes(item.id) ? 1 : "",
            c: !isItemSelectable(item) ? 1 : "",
            d: getItemImage(item),
            e: common_vendor.t(item.goodsName || item.name || "商品"),
            f: item.skuText || item.specText
          }, item.skuText || item.specText ? {
            g: common_vendor.t(item.skuText || item.specText)
          } : {}, {
            h: item.freightType === 3
          }, item.freightType === 3 ? {} : {}, {
            i: getInvalidReason(item)
          }, getInvalidReason(item) ? {
            j: common_vendor.t(getInvalidReason(item))
          } : {}, {
            k: common_vendor.t(formatAmount(item.price)),
            l: getItemStock(item) !== null
          }, getItemStock(item) !== null ? {
            m: common_vendor.t(getItemStock(item))
          } : {}, {
            n: Number(item.quantity || 1) <= 1 || isUpdating(item.id) || !canEditQuantity(item) ? 1 : "",
            o: common_vendor.o(($event) => changeQuantity(item, -1), item.id),
            p: common_vendor.t(Number(item.quantity || 1)),
            q: isReachStockLimit(item) || isUpdating(item.id) || !canEditQuantity(item) ? 1 : "",
            r: common_vendor.o(($event) => changeQuantity(item, 1), item.id),
            s: common_vendor.o(() => {
            }, item.id),
            t: common_vendor.o(($event) => toggleSelect(item), item.id),
            v: common_vendor.o(($event) => remove(item.id), item.id),
            w: item.id
          });
        })
      }) : {
        j: common_vendor.o(goCategory, "b0"),
        k: common_vendor.o(goHome, "31")
      }, {
        l: cartItems.value.length
      }, cartItems.value.length ? {
        m: common_vendor.t(allSelected.value ? "✓" : ""),
        n: allSelected.value ? 1 : "",
        o: common_vendor.o(toggleSelectAll, "c7"),
        p: common_vendor.t(total.value),
        q: common_vendor.t(selectedItems.value.length),
        r: !selectedItems.value.length ? 1 : "",
        s: common_vendor.o(checkout, "0c")
      } : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-fb6ea9e5"]]);
wx.createPage(MiniProgramPage);
