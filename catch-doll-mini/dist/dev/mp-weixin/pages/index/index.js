"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const keyword = common_vendor.ref("");
    const goods = common_vendor.ref([]);
    const homeModules = common_vendor.ref([]);
    const fallbackHome = common_vendor.computed(() => homeModules.value.length === 0);
    const normalizeList = (data) => (data == null ? void 0 : data.records) || (data == null ? void 0 : data.list) || data || [];
    const cover = (item = {}) => utils_api.resolveAssetUrl(String(item.images || item.coverImage || item.imageUrl || "").split(",")[0]);
    const formatPrice = (value) => Number(value || 0).toFixed(2).replace(/\.00$/, "");
    const goodsMeta = (item = {}) => {
      if (item.stock !== void 0 && item.stock !== null && item.stock !== "") {
        return `库存 ${item.stock}`;
      }
      const tags = Array.isArray(item.tags) ? item.tags : String(item.tags || item.tag || item.label || "").split(",");
      return tags.map((tag) => String(tag).trim()).find(Boolean) || "在售";
    };
    const supportedModuleTypes = [
      "HERO",
      "VIDEO",
      "BANNER",
      "NOTICE",
      "TITLE_TEXT",
      "IMAGE_AD",
      "DIVIDER",
      "SEARCH_BAR",
      "GOODS_LIST",
      "GOODS_GRID",
      "GOODS_GROUP",
      "CATEGORY_NAV",
      "COUPON",
      "LIMITED_DISCOUNT",
      "GROUP_BUY",
      "SECKILL",
      "RICH_TEXT",
      "CONTENT_CARD",
      "FANS_GROWTH",
      "PERSONAL_RECOMMEND",
      "LIVE",
      "MEMBER_CARD",
      "CUSTOM_FORM",
      "STORE_SERVICE"
    ];
    const isSupportedModuleType = (type) => supportedModuleTypes.includes(type);
    const parseModuleContent = (rawContent) => {
      if (!rawContent) {
        return {};
      }
      if (typeof rawContent === "string") {
        try {
          const parsed = JSON.parse(rawContent);
          return parsed && typeof parsed === "object" && !Array.isArray(parsed) ? parsed : {};
        } catch (error) {
          return {};
        }
      }
      if (typeof rawContent === "object" && !Array.isArray(rawContent)) {
        return { ...rawContent };
      }
      return {};
    };
    const normalizeHomeModule = (module = {}) => {
      if (!module || typeof module !== "object" || !isSupportedModuleType(module.moduleType)) {
        return null;
      }
      return {
        ...module,
        __content: parseModuleContent(module.contentJson || module.content || module.config || {})
      };
    };
    const normalizeHomeModules = (modules) => normalizeList(modules).map(normalizeHomeModule).filter((module) => module && Number(module.status ?? 1) === 1).sort((left, right) => {
      const leftSort = Number(left.sort ?? left.sortNo ?? 0);
      const rightSort = Number(right.sort ?? right.sortNo ?? 0);
      if (leftSort !== rightSort) {
        return leftSort - rightSort;
      }
      return Number(left.id ?? 0) - Number(right.id ?? 0);
    });
    const moduleContent = (module) => {
      return module && module.__content ? module.__content : parseModuleContent((module == null ? void 0 : module.contentJson) || (module == null ? void 0 : module.content) || (module == null ? void 0 : module.config) || {});
    };
    const moduleBanners = (module) => {
      var _a;
      const content = moduleContent(module);
      return ((_a = content.items) == null ? void 0 : _a.length) ? content.items : [{ title: module.title, imageUrl: content.imageUrl, linkUrl: content.linkUrl }];
    };
    const moduleCategories = (module) => {
      var _a;
      const content = moduleContent(module);
      return ((_a = content.items) == null ? void 0 : _a.length) ? content.items : [];
    };
    const moduleItems = (module) => {
      const content = moduleContent(module);
      return Array.isArray(content.items) && content.items.length ? content.items : [];
    };
    const moduleGoods = (module) => {
      const content = moduleContent(module);
      if (Array.isArray(content.goods) && content.goods.length) {
        return content.goods;
      }
      if (Array.isArray(content.items) && content.items.length) {
        return content.items;
      }
      return goods.value.slice(0, Number(content.limit || 6));
    };
    const moduleCoupons = (module) => {
      var _a, _b;
      const content = moduleContent(module);
      if ((_a = content.coupons) == null ? void 0 : _a.length) {
        return content.coupons;
      }
      return ((_b = content.items) == null ? void 0 : _b.length) ? content.items : [];
    };
    const moduleMarketingItems = (module) => {
      var _a, _b, _c;
      const content = moduleContent(module);
      if ((_a = content.items) == null ? void 0 : _a.length) {
        return content.items;
      }
      if ((_b = content.activities) == null ? void 0 : _b.length) {
        return content.activities;
      }
      return ((_c = content.goods) == null ? void 0 : _c.length) ? content.goods : [];
    };
    const moduleRichText = (module) => {
      const content = moduleContent(module);
      return content.html || content.richText || content.text || "";
    };
    const loadHomeModules = async () => {
      const data = await utils_api.api.homeModules().catch(() => []);
      homeModules.value = normalizeHomeModules(data);
    };
    const loadGoods = async () => {
      const categoryId = common_vendor.index.getStorageSync("categoryId") || void 0;
      const data = await utils_api.api.goodsList({ page: 1, size: 20, keyword: keyword.value, categoryId, status: 1 });
      common_vendor.index.removeStorageSync("categoryId");
      goods.value = normalizeList(data);
    };
    const showInvalidLinkToast = () => {
      common_vendor.index.showToast({ title: "暂不支持该跳转", icon: "none" });
    };
    const isSafeMiniProgramPath = (url = "") => /^\/pages\/[A-Za-z0-9_/-]+(\?[^#\s]*)?$/.test(url);
    const goDetail = (id) => {
      if (!id) {
        showInvalidLinkToast();
        return;
      }
      common_vendor.index.navigateTo({ url: `/pages/goods/detail?id=${id}` });
    };
    const goCategory = (item) => {
      if (!(item == null ? void 0 : item.categoryId)) {
        showInvalidLinkToast();
        return;
      }
      common_vendor.index.setStorageSync("categoryId", item.categoryId);
      common_vendor.index.switchTab({ url: "/pages/category/category" });
    };
    const goLink = (item = {}) => {
      if (item.goodsId) {
        goDetail(item.goodsId);
        return;
      }
      if (item.categoryId) {
        goCategory(item);
        return;
      }
      if (item.linkUrl && isSafeMiniProgramPath(item.linkUrl)) {
        common_vendor.index.navigateTo({ url: item.linkUrl });
        return;
      }
      showInvalidLinkToast();
    };
    common_vendor.onShow(() => {
      Promise.all([loadHomeModules(), loadGoods()]).catch(() => {
      });
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: homeModules.value.length
      }, homeModules.value.length ? {
        b: common_vendor.f(homeModules.value, (module, k0, i0) => {
          return common_vendor.e({
            a: module.moduleType === "HERO"
          }, module.moduleType === "HERO" ? {
            b: common_vendor.t(module.title || "深粮多喜商城"),
            c: common_vendor.t(module.subTitle || "品质好粮油，一站选购"),
            d: common_vendor.t(moduleContent(module).badge || "正品保障")
          } : module.moduleType === "VIDEO" ? {
            f: common_vendor.unref(utils_api.resolveAssetUrl)(moduleContent(module).videoUrl),
            g: common_vendor.unref(utils_api.resolveAssetUrl)(moduleContent(module).coverUrl)
          } : module.moduleType === "BANNER" ? {
            i: common_vendor.f(moduleBanners(module), (banner, index, i1) => {
              return common_vendor.e({
                a: banner.imageUrl
              }, banner.imageUrl ? {
                b: common_vendor.unref(utils_api.resolveAssetUrl)(banner.imageUrl)
              } : {
                c: common_vendor.t(banner.title || module.title || "图片广告")
              }, {
                d: index,
                e: common_vendor.o(($event) => goLink(banner), index)
              });
            })
          } : module.moduleType === "NOTICE" ? {
            k: common_vendor.t(moduleContent(module).text || module.title || "欢迎选购商城好物")
          } : module.moduleType === "CATEGORY_NAV" ? {
            m: common_vendor.f(moduleCategories(module), (item, index, i1) => {
              var _a;
              return common_vendor.e({
                a: item.iconUrl
              }, item.iconUrl ? {
                b: common_vendor.unref(utils_api.resolveAssetUrl)(item.iconUrl)
              } : {
                c: common_vendor.t(((_a = item.name) == null ? void 0 : _a.slice(0, 1)) || "类")
              }, {
                d: common_vendor.t(item.name || "商品分类"),
                e: index,
                f: common_vendor.o(($event) => goCategory(item), index)
              });
            })
          } : module.moduleType === "TITLE_TEXT" ? {
            o: common_vendor.t(module.title || moduleContent(module).title || "精选推荐"),
            p: common_vendor.t(module.subTitle || moduleContent(module).text || "暂无内容")
          } : module.moduleType === "IMAGE_AD" ? {
            r: common_vendor.f(moduleBanners(module), (item, index, i1) => {
              return common_vendor.e({
                a: item.imageUrl
              }, item.imageUrl ? {
                b: common_vendor.unref(utils_api.resolveAssetUrl)(item.imageUrl)
              } : {
                c: common_vendor.t(item.title || module.title || "图片广告")
              }, {
                d: index,
                e: common_vendor.o(($event) => goLink(item), index)
              });
            })
          } : module.moduleType === "DIVIDER" ? common_vendor.e({
            t: module.title || moduleContent(module).text
          }, module.title || moduleContent(module).text ? {
            v: common_vendor.t(module.title || moduleContent(module).text)
          } : {}) : module.moduleType === "SEARCH_BAR" ? {
            x: moduleContent(module).placeholder || "搜索商品、分类",
            y: common_vendor.o(loadGoods, module.id || module.moduleCode),
            z: keyword.value,
            A: common_vendor.o(($event) => keyword.value = $event.detail.value, module.id || module.moduleCode),
            B: common_vendor.t(moduleContent(module).buttonText || "搜索"),
            C: common_vendor.o(loadGoods, module.id || module.moduleCode)
          } : module.moduleType === "GOODS_LIST" || module.moduleType === "GOODS_GRID" || module.moduleType === "GOODS_GROUP" || module.moduleType === "PERSONAL_RECOMMEND" ? common_vendor.e({
            E: common_vendor.t(module.title || (module.moduleType === "PERSONAL_RECOMMEND" ? "猜你喜欢" : "精选商品")),
            F: moduleGoods(module).length
          }, moduleGoods(module).length ? {
            G: common_vendor.f(moduleGoods(module), (item, k1, i1) => {
              return {
                a: cover(item),
                b: common_vendor.t(item.goodsName || item.name),
                c: common_vendor.t(goodsMeta(item)),
                d: common_vendor.t(formatPrice(item.price)),
                e: common_vendor.o(($event) => goDetail(item.id), item.id),
                f: item.id,
                g: common_vendor.o(($event) => goDetail(item.id), item.id)
              };
            })
          } : {}) : module.moduleType === "COUPON" ? common_vendor.e({
            I: common_vendor.t(module.title || "优惠券"),
            J: common_vendor.t(module.subTitle || "领券后下单更优惠"),
            K: moduleCoupons(module).length
          }, moduleCoupons(module).length ? {
            L: common_vendor.f(moduleCoupons(module), (item, index, i1) => {
              return {
                a: common_vendor.t(item.amount || item.value || item.discount || "优惠"),
                b: common_vendor.t(item.title || item.name || "商城优惠券"),
                c: common_vendor.t(item.desc || item.threshold || "领取后使用"),
                d: common_vendor.t(item.buttonText || "领取"),
                e: item.id || index,
                f: common_vendor.o(($event) => goLink(item), item.id || index)
              };
            })
          } : {}) : module.moduleType === "LIMITED_DISCOUNT" ? common_vendor.e({
            N: common_vendor.t(module.title || "限时折扣"),
            O: common_vendor.t(module.subTitle || "限时优惠，售完即止"),
            P: moduleMarketingItems(module).length
          }, moduleMarketingItems(module).length ? {
            Q: common_vendor.f(moduleMarketingItems(module), (item, index, i1) => {
              return common_vendor.e({
                a: item.imageUrl || item.coverImage
              }, item.imageUrl || item.coverImage ? {
                b: common_vendor.unref(utils_api.resolveAssetUrl)(item.imageUrl || item.coverImage)
              } : {}, {
                c: common_vendor.t(item.title || item.name || item.goodsName || "限时优惠"),
                d: common_vendor.t(item.desc || item.timeText || "暂无活动"),
                e: common_vendor.t(item.price || item.discountPrice || item.tag || "限时价"),
                f: item.id || index,
                g: common_vendor.o(($event) => goLink(item), item.id || index)
              });
            })
          } : {}) : module.moduleType === "GROUP_BUY" ? common_vendor.e({
            S: common_vendor.t(module.title || "拼团专区"),
            T: common_vendor.t(module.subTitle || "好友一起买更划算"),
            U: moduleMarketingItems(module).length
          }, moduleMarketingItems(module).length ? {
            V: common_vendor.f(moduleMarketingItems(module), (item, index, i1) => {
              return common_vendor.e({
                a: item.imageUrl || item.coverImage
              }, item.imageUrl || item.coverImage ? {
                b: common_vendor.unref(utils_api.resolveAssetUrl)(item.imageUrl || item.coverImage)
              } : {}, {
                c: common_vendor.t(item.title || item.name || item.goodsName || "拼团好物"),
                d: common_vendor.t(item.people || item.groupSize || 2),
                e: common_vendor.t(item.price || item.groupPrice || "拼团价"),
                f: item.id || index,
                g: common_vendor.o(($event) => goLink(item), item.id || index)
              });
            })
          } : {}) : module.moduleType === "SECKILL" ? common_vendor.e({
            X: common_vendor.t(module.title || "秒杀专区"),
            Y: common_vendor.t(module.subTitle || moduleContent(module).timeText || "限时抢购"),
            Z: moduleMarketingItems(module).length
          }, moduleMarketingItems(module).length ? {
            aa: common_vendor.f(moduleMarketingItems(module), (item, index, i1) => {
              return common_vendor.e({
                a: item.imageUrl || item.coverImage
              }, item.imageUrl || item.coverImage ? {
                b: common_vendor.unref(utils_api.resolveAssetUrl)(item.imageUrl || item.coverImage)
              } : {}, {
                c: common_vendor.t(item.title || item.name || item.goodsName || "秒杀商品"),
                d: common_vendor.t(item.timeText || "即将开始"),
                e: common_vendor.t(item.price || item.seckillPrice || "秒杀价"),
                f: item.id || index,
                g: common_vendor.o(($event) => goLink(item), item.id || index)
              });
            })
          } : {}) : module.moduleType === "RICH_TEXT" ? common_vendor.e({
            ac: moduleRichText(module)
          }, moduleRichText(module) ? {
            ad: moduleRichText(module)
          } : {}) : module.moduleType === "CONTENT_CARD" ? common_vendor.e({
            af: common_vendor.t(module.title || "内容精选"),
            ag: common_vendor.t(module.subTitle || "为你推荐商城动态"),
            ah: moduleItems(module).length
          }, moduleItems(module).length ? {
            ai: common_vendor.f(moduleItems(module), (item, index, i1) => {
              return common_vendor.e({
                a: item.imageUrl || item.coverImage
              }, item.imageUrl || item.coverImage ? {
                b: common_vendor.unref(utils_api.resolveAssetUrl)(item.imageUrl || item.coverImage)
              } : {}, {
                c: common_vendor.t(item.title || item.name || "内容卡片"),
                d: common_vendor.t(item.desc || item.summary || "暂无内容"),
                e: item.id || index,
                f: common_vendor.o(($event) => goLink(item), item.id || index)
              });
            })
          } : {}) : module.moduleType === "FANS_GROWTH" ? {
            ak: common_vendor.t(module.title || "粉丝福利"),
            al: common_vendor.t(module.subTitle || moduleContent(module).desc || "关注后解锁更多福利"),
            am: common_vendor.t(moduleContent(module).buttonText || "立即参与"),
            an: common_vendor.o(($event) => goLink(moduleContent(module)), module.id || module.moduleCode)
          } : module.moduleType === "LIVE" ? common_vendor.e({
            ap: common_vendor.t(module.title || "直播推荐"),
            aq: common_vendor.t(module.subTitle || "好物讲解进行中"),
            ar: moduleMarketingItems(module).length
          }, moduleMarketingItems(module).length ? {
            as: common_vendor.f(moduleMarketingItems(module), (item, index, i1) => {
              return common_vendor.e({
                a: item.imageUrl || item.coverImage
              }, item.imageUrl || item.coverImage ? {
                b: common_vendor.unref(utils_api.resolveAssetUrl)(item.imageUrl || item.coverImage)
              } : {}, {
                c: common_vendor.t(item.title || item.name || "直播间"),
                d: common_vendor.t(item.statusText || "即将开放"),
                e: item.id || index,
                f: common_vendor.o(($event) => goLink(item), item.id || index)
              });
            })
          } : {}) : module.moduleType === "MEMBER_CARD" ? {
            av: common_vendor.t(module.title || "会员中心"),
            aw: common_vendor.t(module.subTitle || moduleContent(module).desc || "会员专享权益"),
            ax: common_vendor.t(moduleContent(module).level || "VIP")
          } : module.moduleType === "CUSTOM_FORM" ? common_vendor.e({
            az: common_vendor.t(module.title || "信息收集"),
            aA: common_vendor.t(module.subTitle || "提交需求后客服将联系你"),
            aB: moduleItems(module).length
          }, moduleItems(module).length ? {
            aC: common_vendor.f(moduleItems(module), (item, index, i1) => {
              return {
                a: common_vendor.t(item.label || item.name || "表单字段"),
                b: item.id || index
              };
            })
          } : {}) : module.moduleType === "STORE_SERVICE" ? common_vendor.e({
            aE: common_vendor.t(module.title || "门店服务"),
            aF: common_vendor.t(module.subTitle || "到店自提、客服咨询与售后服务"),
            aG: moduleItems(module).length
          }, moduleItems(module).length ? {
            aH: common_vendor.f(moduleItems(module), (item, index, i1) => {
              return {
                a: common_vendor.t((item.name || item.title || "服").slice(0, 1)),
                b: common_vendor.t(item.name || item.title || "门店服务"),
                c: item.id || index,
                d: common_vendor.o(($event) => goLink(item), item.id || index)
              };
            })
          } : {}) : {}, {
            e: module.moduleType === "VIDEO",
            h: module.moduleType === "BANNER",
            j: module.moduleType === "NOTICE",
            l: module.moduleType === "CATEGORY_NAV",
            n: module.moduleType === "TITLE_TEXT",
            q: module.moduleType === "IMAGE_AD",
            s: module.moduleType === "DIVIDER",
            w: module.moduleType === "SEARCH_BAR",
            D: module.moduleType === "GOODS_LIST" || module.moduleType === "GOODS_GRID" || module.moduleType === "GOODS_GROUP" || module.moduleType === "PERSONAL_RECOMMEND",
            H: module.moduleType === "COUPON",
            M: module.moduleType === "LIMITED_DISCOUNT",
            R: module.moduleType === "GROUP_BUY",
            W: module.moduleType === "SECKILL",
            ab: module.moduleType === "RICH_TEXT",
            ae: module.moduleType === "CONTENT_CARD",
            aj: module.moduleType === "FANS_GROWTH",
            ao: module.moduleType === "LIVE",
            at: module.moduleType === "MEMBER_CARD",
            ay: module.moduleType === "CUSTOM_FORM",
            aD: module.moduleType === "STORE_SERVICE",
            aI: module.id || module.moduleCode
          });
        })
      } : {}, {
        c: fallbackHome.value
      }, fallbackHome.value ? common_vendor.e({
        d: common_vendor.o(loadGoods, "9e"),
        e: keyword.value,
        f: common_vendor.o(($event) => keyword.value = $event.detail.value, "77"),
        g: common_vendor.o(loadGoods, "0f"),
        h: goods.value.length
      }, goods.value.length ? {
        i: common_vendor.f(goods.value, (item, k0, i0) => {
          return {
            a: cover(item),
            b: common_vendor.t(item.goodsName || item.name),
            c: common_vendor.t(goodsMeta(item)),
            d: common_vendor.t(formatPrice(item.price)),
            e: common_vendor.o(($event) => goDetail(item.id), item.id),
            f: item.id,
            g: common_vendor.o(($event) => goDetail(item.id), item.id)
          };
        })
      } : {
        j: common_vendor.o(loadGoods, "ad")
      }) : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-83a5a03c"]]);
wx.createPage(MiniProgramPage);
