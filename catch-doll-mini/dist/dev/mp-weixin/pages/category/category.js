"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "category",
  setup(__props) {
    const categories = common_vendor.ref([]);
    const goods = common_vendor.ref([]);
    const activeCategoryId = common_vendor.ref(void 0);
    const searchKeyword = common_vendor.ref("");
    const cartCount = common_vendor.ref(0);
    const activeSort = common_vendor.ref("comprehensive");
    const filterDrawerVisible = common_vendor.ref(false);
    const filters = common_vendor.ref({
      minPrice: "",
      maxPrice: "",
      inStock: false,
      certified: "",
      freightType: "",
      goodsType: ""
    });
    const popularKeywords = ["娃娃机", "主板", "摇杆", "礼品"];
    const brandStats = [
      { label: "分类", value: "精选" },
      { label: "配送", value: "快速" },
      { label: "服务", value: "售后" }
    ];
    const sortOptions = [
      { label: "综合", value: "comprehensive" },
      { label: "价格升", value: "price_asc" },
      { label: "价格降", value: "price_desc" },
      { label: "销量", value: "sales" }
    ];
    const freightOptions = [
      { label: "全部", value: "" },
      { label: "固定运费", value: "1" },
      { label: "运费待确认", value: "3" }
    ];
    const goodsTypeOptions = [
      { label: "全部", value: "" },
      { label: "新机整机", value: "1" },
      { label: "配件", value: "2" },
      { label: "二手设备", value: "3" }
    ];
    const categoryName = (item) => item.categoryName || item.name || "分类";
    const flatten = (items = []) => items.flatMap((item) => [item].concat(flatten(item.children || [])));
    const normalizeList = (data) => data.records || data.list || data || [];
    const normalizeGoods = (data) => normalizeList(data).map((item) => ({ ...item }));
    const toNumber = (value) => value === "" || value === void 0 || value === null ? void 0 : Number(value);
    const cover = (item) => utils_api.resolveAssetUrl((item.images || item.coverImage || "").split(",")[0]);
    const goodsTypeLabel = (value) => {
      var _a;
      return ((_a = goodsTypeOptions.find((item) => item.value === String(value))) == null ? void 0 : _a.label) || "商品";
    };
    const formatPrice = (value) => Number(value || 0).toFixed(2).replace(/\.00$/, "");
    const stockValue = (item = {}) => item.stock ?? item.goodsStock ?? item.skuStock ?? item.inventory ?? item.availableStock;
    const stockText = (item) => {
      const value = stockValue(item);
      return value === void 0 || value === null || value === "" ? "-" : value;
    };
    const hasStock = (item) => Number(stockValue(item) || 0) > 0;
    const isCertified = (item) => Boolean(
      item.certified || item.isCertified || item.qualityCertified || Number(item.certificationStatus || 0) === 1 || Number(item.authStatus || 0) === 1
    );
    const cannotSettle = (item) => !hasStock(item) || item.canSettle === false || item.canCheckout === false;
    const goodsCardTags = (item) => {
      const tags = [];
      if (cannotSettle(item)) {
        tags.push({ key: "unavailable", label: hasStock(item) ? "不可结算" : "暂时缺货", type: "danger" });
      }
      if (Number(item.freightType) === 3) tags.push({ key: "freight", label: "运费待确认", type: "warning" });
      if (isCertified(item)) tags.push({ key: "certified", label: "已认证", type: "success" });
      tags.push({ key: "goodsType", label: goodsTypeLabel(item.goodsType), type: "" });
      return tags.slice(0, 2);
    };
    const activeCategory = common_vendor.computed(() => categories.value.find((item) => item.id === activeCategoryId.value) || categories.value[0]);
    const activeCategoryName = common_vendor.computed(() => activeCategory.value ? categoryName(activeCategory.value) : "全部商品");
    const normalizedKeyword = common_vendor.computed(() => searchKeyword.value.trim());
    const minPriceValue = common_vendor.computed(() => toNumber(filters.value.minPrice));
    const maxPriceValue = common_vendor.computed(() => toNumber(filters.value.maxPrice));
    const priceError = common_vendor.computed(() => minPriceValue.value !== void 0 && maxPriceValue.value !== void 0 && minPriceValue.value > maxPriceValue.value);
    const hasActiveFilters = common_vendor.computed(() => selectedFilterChips.value.length > 0);
    const activeFilterCount = common_vendor.computed(() => selectedFilterChips.value.length);
    const visibleGoods = common_vendor.computed(() => goods.value);
    const selectedFilterChips = common_vendor.computed(() => {
      const chips = [];
      if (filters.value.minPrice || filters.value.maxPrice) {
        const min = filters.value.minPrice || "不限";
        const max = filters.value.maxPrice || "不限";
        chips.push({ key: "price", label: `${min}-${max} 元` });
      }
      if (filters.value.inStock) chips.push({ key: "inStock", label: "有库存" });
      if (filters.value.certified === "true") chips.push({ key: "certified", label: "已认证" });
      if (filters.value.certified === "false") chips.push({ key: "certified", label: "未认证" });
      const freight = freightOptions.find((item) => item.value === filters.value.freightType);
      if (freight == null ? void 0 : freight.value) chips.push({ key: "freightType", label: freight.label });
      const type = goodsTypeOptions.find((item) => item.value === filters.value.goodsType);
      if (type == null ? void 0 : type.value) chips.push({ key: "goodsType", label: type.label });
      return chips;
    });
    const buildGoodsListParams = () => {
      const params = {
        page: 1,
        size: 20,
        keyword: normalizedKeyword.value,
        categoryId: activeCategoryId.value,
        status: 1,
        sortBy: activeSort.value
      };
      if (filters.value.minPrice !== "") params.minPrice = minPriceValue.value;
      if (filters.value.maxPrice !== "") params.maxPrice = maxPriceValue.value;
      if (filters.value.inStock) params.inStock = true;
      if (filters.value.certified !== "") params.certified = filters.value.certified === "true";
      if (filters.value.freightType !== "") params.freightType = Number(filters.value.freightType);
      if (filters.value.goodsType !== "") params.goodsType = Number(filters.value.goodsType);
      return params;
    };
    const filterByAdvancedCriteria = (items) => items.filter((item) => {
      const price = Number(item.price || 0);
      if (minPriceValue.value !== void 0 && price < minPriceValue.value) return false;
      if (maxPriceValue.value !== void 0 && price > maxPriceValue.value) return false;
      if (filters.value.inStock && !hasStock(item)) return false;
      if (filters.value.certified === "true" && !isCertified(item)) return false;
      if (filters.value.certified === "false" && isCertified(item)) return false;
      if (filters.value.freightType && Number(item.freightType) !== Number(filters.value.freightType)) return false;
      if (filters.value.goodsType && Number(item.goodsType) !== Number(filters.value.goodsType)) return false;
      return true;
    });
    const sortGoodsLocally = (items) => {
      const sorted = [...items];
      if (activeSort.value === "price_asc") {
        sorted.sort((a, b) => Number(a.price || 0) - Number(b.price || 0));
      } else if (activeSort.value === "price_desc") {
        sorted.sort((a, b) => Number(b.price || 0) - Number(a.price || 0));
      } else if (activeSort.value === "sales") {
        sorted.sort((a, b) => Number(b.sales || b.saleCount || 0) - Number(a.sales || a.saleCount || 0));
      }
      return sorted;
    };
    const applyLocalFallback = (items) => sortGoodsLocally(filterByAdvancedCriteria(items));
    const loadCategories = async () => {
      const data = await utils_api.api.categoryTree().catch(() => []);
      categories.value = flatten(Array.isArray(data) ? data : normalizeList(data));
      if (!activeCategoryId.value && categories.value.length) {
        activeCategoryId.value = categories.value[0].id;
      }
    };
    const loadGoods = async () => {
      if (priceError.value) {
        common_vendor.index.showToast({ title: "最低价不能高于最高价", icon: "none" });
        return;
      }
      const data = await utils_api.api.goodsList(buildGoodsListParams()).catch(() => ({ records: [] }));
      goods.value = applyLocalFallback(normalizeGoods(data));
    };
    const clearSearch = async () => {
      searchKeyword.value = "";
      await loadGoods();
    };
    const clearFilters = async () => {
      filters.value = {
        minPrice: "",
        maxPrice: "",
        inStock: false,
        certified: "",
        freightType: "",
        goodsType: ""
      };
      await loadGoods();
    };
    const removeFilterChip = async (chip) => {
      if (chip.key === "price") {
        filters.value.minPrice = "";
        filters.value.maxPrice = "";
      } else if (chip.key === "inStock") {
        filters.value.inStock = false;
      } else {
        filters.value[chip.key] = "";
      }
      await loadGoods();
    };
    const openFilterDrawer = () => {
      filterDrawerVisible.value = true;
    };
    const closeFilterDrawer = () => {
      filterDrawerVisible.value = false;
    };
    const applyFilters = async () => {
      if (priceError.value) return;
      filterDrawerVisible.value = false;
      await loadGoods();
    };
    const toggleInStock = async () => {
      filters.value.inStock = !filters.value.inStock;
      await loadGoods();
    };
    const selectSort = async (sortBy) => {
      activeSort.value = sortBy;
      await loadGoods();
    };
    const loadCartCount = async () => {
      const data = await utils_api.api.cartList().catch(() => []);
      const items = normalizeList(data);
      cartCount.value = items.reduce((sum, item) => sum + Number(item.quantity || 1), 0);
    };
    const selectCategory = async (item) => {
      activeCategoryId.value = item.id;
      await loadGoods();
    };
    const goDetail = (id) => {
      common_vendor.index.navigateTo({ url: "/pages/goods/detail?id=" + id });
    };
    const goCart = () => {
      common_vendor.index.switchTab({ url: "/pages/cart/cart" });
    };
    const addToCart = async (item) => {
      if (!hasStock(item)) return;
      if (!utils_api.requireLogin()) return;
      await utils_api.api.addCart({ goodsId: item.id, quantity: 1 });
      common_vendor.index.showToast({ title: "已加入购物车", icon: "success" });
      await loadCartCount();
    };
    common_vendor.onShow(async () => {
      await loadCategories();
      await loadGoods();
      loadCartCount().catch(() => {
      });
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.o(goCart, "c0"),
        b: common_vendor.o(loadGoods, "e9"),
        c: searchKeyword.value,
        d: common_vendor.o(($event) => searchKeyword.value = $event.detail.value, "19"),
        e: normalizedKeyword.value
      }, normalizedKeyword.value ? {
        f: common_vendor.o(clearSearch, "22")
      } : {}, {
        g: common_vendor.o(loadGoods, "a0"),
        h: common_vendor.f(brandStats, (item, k0, i0) => {
          return {
            a: common_vendor.t(item.value),
            b: common_vendor.t(item.label),
            c: item.label
          };
        }),
        i: common_vendor.f(categories.value, (item, k0, i0) => {
          return {
            a: common_vendor.t(categoryName(item)),
            b: item.id,
            c: activeCategoryId.value === item.id ? 1 : "",
            d: common_vendor.o(($event) => selectCategory(item), item.id)
          };
        }),
        j: common_vendor.t(activeCategoryName.value),
        k: common_vendor.t(visibleGoods.value.length),
        l: filters.value.inStock ? 1 : "",
        m: common_vendor.o(toggleInStock, "73"),
        n: common_vendor.f(sortOptions, (option, k0, i0) => {
          return {
            a: common_vendor.t(option.label),
            b: option.value,
            c: activeSort.value === option.value ? 1 : "",
            d: common_vendor.o(($event) => selectSort(option.value), option.value)
          };
        }),
        o: common_vendor.t(activeFilterCount.value ? activeFilterCount.value : ""),
        p: activeFilterCount.value ? 1 : "",
        q: common_vendor.o(openFilterDrawer, "fd"),
        r: selectedFilterChips.value.length
      }, selectedFilterChips.value.length ? {
        s: common_vendor.f(selectedFilterChips.value, (chip, k0, i0) => {
          return {
            a: common_vendor.t(chip.label),
            b: chip.key,
            c: common_vendor.o(($event) => removeFilterChip(chip), chip.key)
          };
        }),
        t: common_vendor.o(clearFilters, "be")
      } : {}, {
        v: visibleGoods.value.length
      }, visibleGoods.value.length ? {
        w: common_vendor.f(visibleGoods.value, (item, k0, i0) => {
          return {
            a: cover(item),
            b: common_vendor.t(item.goodsName || item.name),
            c: common_vendor.f(goodsCardTags(item), (tag, k1, i1) => {
              return {
                a: common_vendor.t(tag.label),
                b: tag.key,
                c: common_vendor.n(tag.type)
              };
            }),
            d: common_vendor.t(formatPrice(item.price)),
            e: common_vendor.t(stockText(item)),
            f: common_vendor.t(hasStock(item) ? "+" : "缺"),
            g: !hasStock(item) ? 1 : "",
            h: common_vendor.o(($event) => addToCart(item), item.id),
            i: item.id,
            j: !hasStock(item) ? 1 : "",
            k: common_vendor.o(($event) => goDetail(item.id), item.id)
          };
        })
      } : common_vendor.e({
        x: common_vendor.f(popularKeywords, (keyword, k0, i0) => {
          return {
            a: common_vendor.t(keyword),
            b: keyword
          };
        }),
        y: hasActiveFilters.value
      }, hasActiveFilters.value ? {
        z: common_vendor.o(clearFilters, "bd")
      } : {
        A: common_vendor.o(loadGoods, "16")
      }, {
        B: normalizedKeyword.value
      }, normalizedKeyword.value ? {
        C: common_vendor.o(clearSearch, "54")
      } : {}), {
        D: filterDrawerVisible.value
      }, filterDrawerVisible.value ? {
        E: common_vendor.o(closeFilterDrawer, "a5")
      } : {}, {
        F: filterDrawerVisible.value
      }, filterDrawerVisible.value ? common_vendor.e({
        G: common_vendor.o(closeFilterDrawer, "7f"),
        H: selectedFilterChips.value.length
      }, selectedFilterChips.value.length ? {
        I: common_vendor.f(selectedFilterChips.value, (chip, k0, i0) => {
          return {
            a: common_vendor.t(chip.label),
            b: chip.key,
            c: common_vendor.o(($event) => removeFilterChip(chip), chip.key)
          };
        })
      } : {}, {
        J: filters.value.minPrice,
        K: common_vendor.o(($event) => filters.value.minPrice = $event.detail.value, "8f"),
        L: filters.value.maxPrice,
        M: common_vendor.o(($event) => filters.value.maxPrice = $event.detail.value, "a2"),
        N: priceError.value
      }, priceError.value ? {} : {}, {
        O: !filters.value.inStock ? 1 : "",
        P: common_vendor.o(($event) => filters.value.inStock = false, "b6"),
        Q: filters.value.inStock ? 1 : "",
        R: common_vendor.o(($event) => filters.value.inStock = true, "9f"),
        S: filters.value.certified === "" ? 1 : "",
        T: common_vendor.o(($event) => filters.value.certified = "", "99"),
        U: filters.value.certified === "true" ? 1 : "",
        V: common_vendor.o(($event) => filters.value.certified = "true", "83"),
        W: filters.value.certified === "false" ? 1 : "",
        X: common_vendor.o(($event) => filters.value.certified = "false", "0e"),
        Y: common_vendor.f(freightOptions, (option, k0, i0) => {
          return {
            a: common_vendor.t(option.label),
            b: option.value,
            c: filters.value.freightType === option.value ? 1 : "",
            d: common_vendor.o(($event) => filters.value.freightType = option.value, option.value)
          };
        }),
        Z: common_vendor.f(goodsTypeOptions, (option, k0, i0) => {
          return {
            a: common_vendor.t(option.label),
            b: option.value,
            c: filters.value.goodsType === option.value ? 1 : "",
            d: common_vendor.o(($event) => filters.value.goodsType = option.value, option.value)
          };
        }),
        aa: common_vendor.o(clearFilters, "ee"),
        ab: priceError.value ? 1 : "",
        ac: common_vendor.o(applyFilters, "db")
      }) : {}, {
        ad: cartCount.value
      }, cartCount.value ? {
        ae: common_vendor.t(cartCount.value)
      } : {}, {
        af: common_vendor.o(goCart, "46")
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-4046d630"]]);
wx.createPage(MiniProgramPage);
