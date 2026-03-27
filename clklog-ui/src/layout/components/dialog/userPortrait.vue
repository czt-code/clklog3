<template>
  <div>
    <el-dialog
      :visible.sync="centerDialogVisible"
      :modal-append-to-body="false"
      width="80%"
      top="8vh"
      @close="resetForm()"
    >
      <div class="el-dialog-div" v-if="!refreshFlag">
        <div class="left-item">
          <div
            v-loading="userInfoLoading"
            class="visitorInfo commonBackgrond public-hoverItem"
          >
            <div class="setImg">
              <img src="@/assets/images/avator.png" alt="" />
            </div>
            <div class="visitDetail">
              <div class="title common-title">用户信息</div>
              <div style="display: flex">
                <div class="gap" style="width: 100%">
                  <div style="display: flex">
                    <div
                      class="lable setFont"
                      style="width: 50%; padding-right: 10px"
                      v-if="userBaseInfo && userBaseInfo.userId"
                    >
                      ID:
                      <el-popover
                        placement="top-start"
                        trigger="hover"
                        v-if="userBaseInfo.userId.length > 23"
                      >
                        <div style="font-size: 12px">
                          {{ userBaseInfo.userId }}
                        </div>
                        <div
                          slot="reference"
                          class="overItem"
                          style="cursor: pointer"
                        >
                          {{ userBaseInfo.userId || "--" }}
                        </div>
                      </el-popover>
                      <div v-else class="overItem">
                        {{ userBaseInfo.userId || "--" }}
                      </div>
                    </div>
                    <div
                      class="lable"
                      v-if="userBaseInfo.visitorType"
                      style="width: 50%; text-align: right; padding-left: 10px"
                    >
                      类型：
                      <span>{{ userBaseInfo.visitorType }}</span>
                    </div>
                  </div>

                  <div style="display: flex; justify-content: space-between">
                    <div
                      class="lable"
                      style="width: 50%; text-align: left"
                      v-if="userBaseInfo.country || userBaseInfo.city"
                    >
                      地域：
                      <span
                        >{{ userBaseInfo.country }}
                        {{ userBaseInfo.city }}</span
                      >
                    </div>
                  </div>
                  <div class="lable" v-if="userBaseInfo.channel">
                    渠道：
                    <span>{{ userBaseInfo.channel }}</span>
                  </div>
                </div>
              </div>
              <div
                style="
                  width: 100%;
                  overflow: hidden;
                  white-space: nowrap;
                  text-overflow: ellipsis;
                  padding-top: 7px;
                "
                v-if="userBaseInfo.client_ip"
              >
                IP：
                <span>{{ userBaseInfo.client_ip }}</span>
              </div>
            </div>
          </div>

          <div
            v-loading="userInfoLoading"
            class="total commonBackgrond public-hoverItem"
          >
            <div class="total_lable common-title">总计</div>
            <div class="total-head setFont">
              此用户在{{ userBaseInfo.visitCount }}次的访问中，共访问了{{
                userBaseInfo.pv
              }}个页面， 访问总耗时为{{
                formatTimeData(userBaseInfo.visitTime)
              }}。 <br />每次访问的平均访问时长为{{
                formatTimeData(userBaseInfo.avgVisitTime)
              }}，平均访问页数为{{ userBaseInfo.avgPv }}
              页。
            </div>
            <div class="visit_Time">
              <div class="firstTime">
                <span>首次访问时间</span>
                <div class="detailTime">{{ userBaseInfo.firstTime }}</div>
              </div>
              <div class="lastTime">
                <span>最后访问时间</span>
                <div class="detailTime">{{ userBaseInfo.latestTime }}</div>
              </div>
            </div>
          </div>

          <div
            class="tagBlock commonBackgrond public-hoverItem"
            style="margin-top: 20px"
            v-loading="userPropLoad"
          >
            <span class="device-label common-title"> 用户属性 </span>
            <div style="max-height: 400px; overflow: auto">
              <div
                v-if="isEmptyObject(userPropList)"
                class="tagList"
                style="
                  margin-top: 10px;
                  display: flex;
                  width: 100%;
                  box-sizing: border-box;
                "
              >
                <div
                  class="listItem"
                  style="display: flex; min-width: 50%"
                  v-for="(value, key) in userPropList"
                  :key="key"
                >
                  <div style="display: flex; min-width: 50%">
                    <p>{{ key }}:</p>
                    <span style="margin-left: 5px">{{
                      formatValue(key, value)
                    }}</span>
                  </div>
                </div>
              </div>
              <div
                v-else
                style="
                  height: 100px;
                  width: 100%;
                  text-align: center;
                  line-height: 70px;
                "
              >
                暂无数据
              </div>
            </div>
          </div>

          <div
            v-loading="userInfoLoading"
            class="device commonBackgrond public-hoverItem"
          >
            <span class="device-label common-title">设备</span>
            <div class="describe setFont">
              <!-- 来自智能手机设备的
              <div class="number">{{ userBaseInfo.visitCount }}</div>
              次访问： -->
              {{ userBaseInfo.manufacturer }}
            </div>
          </div>
          <div
            v-loading="userInfoLoading"
            class="whereFrom commonBackgrond public-hoverItem"
          >
            <span class="device-label common-title"> 位置 </span>
            <div
              class="describe setFont"
              style="
                display: flex;
                flex-direction: column;
                line-height: 20px;
                margin-top: 5px;
              "
            >
              <div style="display: flex; flex-wrap: wrap">
                <div
                  style="
                    display: flex;
                    margin-right: 10px;
                    margin-top: 5px;
                    box-sizing: border-box;
                  "
                  v-for="(item, index) in userBaseInfo.areaList"
                  :key="index"
                >
                  {{
                    item.country == "中国" ? "" : item.country + item.province
                  }}
                  {{ item.province }}
                  <div class="number" style="white-space: nowrap">
                    {{ item.city == item.province ? "" : item.city }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div
          class="right-item commonBackgrond"
          :style="
            activeTab == 'userTag' ? 'min-height:500px' : 'min-height:900px'
          "
        >
          <el-tabs @tab-click="handleTabEvent" v-model="activeTab">
            <el-tab-pane label="用户画像" name="userTag">
              <div v-loading="userProfileLoading">
                <!-- 用户标签 -->
                <div class="tagBlock commonBackgrond public-hoverItem">
                  <div class="common-title">用户标签</div>
                  <div
                    class="tagList"
                    style="
                      display: flex;
                      margin-top: 5px;
                      max-height: 300px;
                      overflow-y: auto;
                    "
                  >
                    <div
                      v-for="(item, index) in portraitObj.tagList"
                      :key="index"
                      style="
                        display: flex;
                        flex-wrap: wrap;
                        overflow-y: auto;
                        margin-bottom: 15px;
                      "
                    >
                      <div style="display: flex; margin-right: 50px">
                        <div>
                          {{ item.displayName + " : " || "--" }}
                        </div>
                        <p style="color: #2c7be5; margin-left: 5px">
                          {{ filterTagType(item) }}
                        </p>
                      </div>
                    </div>
                  </div>
                  <div
                    v-show="portraitObj.tagList.length == 0"
                    style="
                      display: flex;
                      align-items: center;
                      justify-content: center;
                      height: 80px;
                    "
                  >
                    暂无数据
                  </div>
                </div>
                <!-- 用户分群 -->
                <div
                  class="tagBlock commonBackgrond public-hoverItem"
                  style="margin-top: 20px"
                >
                  <div class="common-title">用户分群</div>
                  <div
                    class="tagList"
                    style="
                      display: flex;
                      margin-top: 5px;
                      max-height: 300px;
                      overflow-y: auto;
                    "
                  >
                    <div
                      v-for="(item, index) in portraitObj.groupList"
                      :key="index"
                      style="display: flex; flex-wrap: wrap; overflow-y: auto"
                      :style="index == 0 ? '' : 'margin-bottom:15px'"
                    >
                      <div style="display: flex; margin-right: 50px">
                        <!-- <div> -->
                        {{ item.displayName }}
                        <!-- </div> -->
                        <!-- <p style="color: #2c7be5; margin-left: 5px">
                          {{ filterTagType(item) }}
                        </p> -->
                      </div>
                    </div>
                  </div>
                  <div
                    v-show="portraitObj.groupList.length == 0"
                    style="
                      display: flex;
                      align-items: center;
                      justify-content: center;
                      height: 80px;
                    "
                  >
                    暂无数据
                  </div>
                </div>
              </div>
            </el-tab-pane>
            <el-tab-pane label="访问历史" name="visitHistory"> </el-tab-pane>

            <el-row v-if="activeTab == 'visitHistory'">
              <div v-loading="sessionListLoading">
                <div class="right-head"></div>
                <div class="warry-body">
                  <div
                    class="right-body"
                    v-for="(item, index) in visitorSessionList"
                    :key="index"
                  >
                    <div class="right_body-con public-hoverItem">
                      <div class="right_body_title">
                        <div class="body-left common-title">
                          访问#{{ getIndex(index) }}
                        </div>
                        <div class="body-right">
                          {{ item.firstTime }} &nbsp;&nbsp;
                        </div>
                      </div>
                      <div class="line"></div>
                      <div class="right_body_http">
                        <div class="right_ip">IP：</div>
                        <div
                          v-for="(ipItem, ip_idx) in item.rows"
                          :key="ip_idx"
                        >
                          <div
                            style="
                              display: flex;
                              align-items: center;
                              height: 28px;
                              padding-left: 23px;
                            "
                          >
                            <span class="right_single_font">{{
                              ipItem.clientIp
                            }}</span>
                            <span class="right_single_font"
                              >{{ ipItem.province }}
                            </span>
                          </div>
                        </div>
                        <div
                          v-loading="
                            clickIndex == index && sessionUriListLoading
                          "
                          style="
                            line-height: 20px;
                            box-sizing: border-box;
                            padding-bottom: 20px;
                            cursor: pointer;
                          "
                          @click="toVisitHttp(item, index)"
                        >
                          {{ item.visitTime }}中的{{ item.pv }}个页面
                        </div>

                        <div
                          style="
                            text-align: left;
                            max-height: 500px;
                            overflow-y: auto;
                            overflow-x: hidden;
                          "
                          v-if="item.httpList.length > 0"
                        >
                          <div
                            v-for="(val, val_idx) in item.httpList[0]"
                            :key="val_idx"
                          >
                            <div style="display: flex; box-sizing: border-box">
                              <div
                                style="
                                  box-sizing: border-box;
                                  margin-right: 25px;
                                  height: 100%;
                                  display: flex;
                                  flex-direction: column;
                                  align-items: center;
                                "
                              >
                                <i
                                  class="el-icon-link"
                                  style="font-size: 16px"
                                ></i>
                                <div
                                  style="
                                    width: 1px;
                                    min-height: 30px;
                                    border-left: 1px solid #b8b8b8;
                                    margin-top: 3px;
                                  "
                                ></div>
                              </div>
                              <div>
                                <div
                                  style="
                                    box-sizing: border-box;
                                    min-height: 15px;
                                    line-height: 18px;
                                    color: #4d4d4d;
                                  "
                                >
                                  <div>{{ val.logTime }}</div>
                                  <div>{{ val.title }}</div>
                                </div>
                                <div
                                  style="
                                    box-sizing: border-box;
                                    min-height: 15px;
                                    line-height: 18px;
                                    margin-bottom: 10px;
                                  "
                                >
                                  <a
                                    v-if="filterUrl(val.uri)"
                                    :href="val.uri"
                                    target="_blank"
                                    >{{ val.uri }}</a
                                  >
                                  <div v-else style="color: #4d4d4d">
                                    {{ val.uri }}
                                  </div>
                                </div>
                              </div>
                            </div>
                          </div>
                          <div
                            @click="tomoreEvent(item, index)"
                            v-if="
                              item.httpList.length > 0 &&
                              item.pv > item.httpList[0].length
                            "
                            class="loadMore"
                          >
                            加载更多
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
                <div class="block">
                  <el-pagination
                    v-if="visitorSessionList && visitorSessionList.length > 0"
                    next-text="下一页"
                    :pager-count="5"
                    :current-page="currentPage"
                    :page-size="pageSize"
                    :total="total"
                    @size-change="handleSizeChange"
                    @current-change="handleCurrentChange"
                  />
                </div>
              </div>
            </el-row>
          </el-tabs>
        </div>
      </div>
      <div
        v-else
        style="
          height: 700px;
          text-align: center;
          margin-top: 400px;
          cursor: pointer;
        "
      >
        用户访问详细画像数据处理中，请稍后。
        <div>点击刷新</div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  getUserDetailInfo,
  getUserSessionUriList,
  getUserSessionList,
  getUserProp,
} from "@/api/upsapi/userportrait.js";
import { getTagValueList } from "@/api/upsapi/tagmanage.js";

import { formatTime } from "@/utils/format";
export default {
  data() {
    return {
      total: 0,
      pageSize: 10,
      currentPage: 1,
      centerDialogVisible: false,
      userBaseInfo: {},
      visitorSessionList: null,
      userId: null,
      clickIndex: -1,
      visitListUrl: null,
      allVisitListUrl: [],
      refreshFlag: false, //默认有id
      activeTab: "userTag",
      userTagList: [],
      userInfoLoading: false,
      sessionListLoading: false,
      sessionUriListLoading: false,
      userProfileLoading: false,
      userPropList: {},
      userPropLoad: false,
      portraitObj: {
        groupList: [],
        tagList: [],
      },
    };
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  methods: {
    filterTagType(sub) {
      switch (sub.valueType) {
        case "Datetime":
          return sub.valueDatetime;
        case "Number":
          return sub.valueNumber;
        case "String":
          // if (sub.valueString == "true" || sub.valueString == "isSet") {
          //   return "存在";
          // } else if (sub.valueString == "false" || sub.valueString == "notSet") {
          //   return "不存在";
          // } else {
          //   return sub.valueString;
          // }
          return sub.valueString;
        case "Boolean":
          return sub.valueBoolean ? "是" : "否";
      }
    },
    callMethod(val, from) {
      this.userPropList = {};
      this.userId = val;
      this.activeTab = "userTag";
      this.getVisitorDetailinfo();
      this.getTagValueListApi(); //用户标签模块列表
      this.centerDialogVisible = true;
      this.currentPage = 1;
      this.visitListUrl = null;
    },
    handleTabEvent(val) {
      if (val.index == 1) {
        this.getVisitorSessionList();
      } else {
        this.getTagValueListApi(); //用户标签模块列表
      }
    },
    getTagValueListApi() {
      this.userProfileLoading = true;
      let params = {
        projectName: this.projectName,
        userId: this.userId,
      };
      this.userTagList = [];
      getTagValueList(params)
        .then((res) => {
          if (res.data) {
            let tagList = res.data.filter((item) => item.type === "tag");
            let groupList = res.data.filter((item) => item.type === "group");
            this.portraitObj.tagList = [];
            tagList.forEach((item) => {
              item.tagValues.forEach((tagValue) => {
                const newTagValue = {
                  ...tagValue,
                  tableName: item.tableName,
                  displayName: item.displayName,
                };
                this.portraitObj.tagList.push(newTagValue);
              });
            });
            this.portraitObj.groupList = [];
            groupList.forEach((item) => {
              item.tagValues.forEach((tagValue) => {
                const newTagValue = {
                  ...tagValue,
                  tableName: item.tableName,
                  displayName: item.displayName,
                };
                this.portraitObj.groupList.push(newTagValue);
              });
            });
            this.userProfileLoading = false;
          }
        })
        .catch(() => {
          this.userProfileLoading = false;
        });
    },

    isEmptyObject(userPropList) {
      if (userPropList && Object.keys(userPropList).length === 0) {
        return false;
      }
      return true;
    },
    formatValue(key, value) {
      // 格式化时间戳，如果是时间类型
      if (key.includes("时间")) {
        return this.formatTimestamp(value) || "--";
      }

      // 处理数组格式的数据，如果是以[开头和]结尾的字符串
      if (
        typeof value === "string" &&
        value.startsWith("[") &&
        value.endsWith("]")
      ) {
        try {
          // 尝试解析为数组
          const arrayValue = JSON.parse(value);
          if (Array.isArray(arrayValue)) {
            return arrayValue.join(", ");
          }
        } catch (e) {
          // 如果解析失败，返回原值
          return value || "--";
        }
      }

      return value || "--";
    },
    formatTimestamp(timestamp) {
      const date = new Date(timestamp);
      return `${date.getFullYear()}-${
        date.getMonth() + 1
      }-${date.getDate()} ${date.getHours()}:${date.getMinutes()}:${date.getSeconds()}`;
    },

    filterUrl(uri) {
      var regExp = /^(http:\/\/|https:\/\/|www\.)/;
      return regExp.test(uri);
    },
    formatTimeData(val) {
      return formatTime(Math.floor(val));
    },
    getIndex(index) {
      return this.total - ((this.currentPage - 1) * this.pageSize + index);
    },

    // 触发点击接口事件内容
    toVisitHttp(val, index) {
      this.visitListUrl = null; //重新赋值
      this.getVisitorSessionUriList(val);
      this.clickIndex = index;
    },

    tomoreEvent(item, index) {
      if (item.clickMore) {
        if (item.clickMore + 10 > item.pv) {
          item.clickMore = item.pv;
        } else {
          item.clickMore = item.clickMore + 10;
        }
      } else {
        item.clickMore = 20;
      }
      const copyArray = JSON.parse(JSON.stringify(this.visitorSessionList));
      const abc = JSON.parse(
        JSON.stringify(item.allHttpList[0].slice(0, item.clickMore))
      );
      copyArray[index].httpList = [abc];
      this.visitorSessionList = copyArray;
    },
    handleSizeChange(val) {
      this.currentPage = 1;
      this.pageSize = val;
      this.getVisitorSessionList();
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.getVisitorSessionList();
    },
    resetForm(val) {
      this.userBaseInfo = {};
    },

    // 左侧内容
    getVisitorDetailinfo() {
      let params = {
        projectName: this.projectName,
        userId: this.userId,
      };
      this.userInfoLoading = true;
      this.userPropLoad = true;
      getUserDetailInfo(params)
        .then((res) => {
          this.refreshFlag = false;
          this.userInfoLoading = false;
          if (res.code == 200) {
            if (res.data) {
              this.userBaseInfo = res.data;
              this.userBaseInfo.avgPv = Math.floor(this.userBaseInfo.avgPv);

              getUserProp(params)
                .then((res) => {
                  if (res.data) {
                    this.userPropLoad = false;
                    this.userPropList = res.data;
                  }
                })
                .catch(() => {
                  this.userPropLoad = false;
                });
            } else {
              this.refreshFlag = true;
            }
          }
        })
        .catch(() => {
          this.userInfoLoading = false;
          this.userPropLoad = false;
        });
    },
    // 右侧内容
    getVisitorSessionList() {
      this.sessionListLoading = true;
      let params = {
        userId: this.userId,
        pageNum: this.currentPage,
        pageSize: this.pageSize,
        projectName: this.projectName,
      };
      getUserSessionList(params)
        .then((res) => {
          this.sessionListLoading = false;
          if (res.code == 200) {
            this.total = res.data.total;
            this.visitorSessionList = res.data.rows;

            this.visitorSessionList.map((item) => {
              item.httpList = [];
              item.allHttpList = [];
              item.visitTime = formatTime(Math.floor(item.visitTime));
            });
            // 初始加载第一页
            if (this.visitorSessionList.length > 0) {
              this.toVisitHttp(this.visitorSessionList[0], 0);
            }
          }
        })
        .catch(() => {
          this.sessionListLoading = false;
        });
    },
    // 点击事件调用接口数据
    // firstTime  yyyy-MM-dd HH:mm:ss
    getVisitorSessionUriList(val) {
      this.sessionUriListLoading = true;
      let params = {
        pageNum: 1,
        pageSize: val.pv,
        userId: val.userId,
        eventSessionId: val.eventSessionId,
        projectName: this.projectName,
        firstTime: val.firstTime,
      };
      getUserSessionUriList(params)
        .then((res) => {
          this.sessionUriListLoading = false;
          if (res.code == 200) {
            this.visitListUrl = res.data.rows;
            this.visitorSessionList.map((i) => {
              if (i.eventSessionId == this.visitListUrl[0].eventSessionId) {
                if (i.httpList.length > 0) {
                  i.httpList = [];
                  i.allHttpList = [];
                  i.httpList.push(
                    JSON.parse(JSON.stringify(this.visitListUrl.slice(0, 10)))
                  );
                  i.allHttpList.push(
                    JSON.parse(JSON.stringify(this.visitListUrl))
                  );
                } else {
                  i.httpList.push(
                    JSON.parse(JSON.stringify(this.visitListUrl.slice(0, 10)))
                  );
                  i.allHttpList.push(
                    JSON.parse(JSON.stringify(this.visitListUrl))
                  );
                }
              }
            });
          }
        })
        .catch(() => {
          this.sessionUriListLoading = false;
        });
    },
  },
};
</script>

<style lang="scss" scoped>
@import "~@/styles/components/el-pagination.scss";
::v-deep {
  .el-tabs__item {
    font-size: 15px;
    font-weight: bold !important;
  }
  .el-tabs__header {
    padding: 0 15px;
    background: #fff;
    border-radius: 6px;
  }
  .el-tabs__nav-wrap::after {
    background: #fff;
  }
  .el-dialog__header {
    background-color: #edf2f9;
  }
  .el-dialog__body {
    background-color: #edf2f9;
    padding: 15px 15px;
  }
}
.setFont {
  font-size: 14px;
}
.commonBackgrond {
  background-color: #fff;
}
.common-title {
  font-size: 15px;
  font-weight: 600;
  line-height: 31px;
  color: #4d4d4d !important;
}
.el-dialog-div {
  display: flex;
  justify-content: center;
  .left-item {
    min-height: 900px;
    width: 50%;
    padding: 0 20px;
    box-sizing: border-box;
    .visitorInfo {
      width: 100%;
      overflow: hidden;
      min-height: 100px;
      border-radius: 6px;
      display: flex;
      padding: 15px;
      box-sizing: border-box;
      .setImg {
        width: 90px;
        height: 100%;
        display: flex;
        margin-top: 7px;
        box-sizing: border-box;
        img {
          width: 89px;
          height: 90px;
          object-fit: cover;
          background: rgba(0, 0, 0, 0);
          border-radius: 50%;
        }
      }
      .visitDetail {
        box-sizing: border-box;
        overflow: hidden;
        min-height: 100px;
        margin-left: 20px;
      }
      .lable {
        display: flex;
        line-height: 26px;
        font-weight: 500;
        color: rgb(77, 77, 77);
        white-space: nowrap;
        align-items: center;
        text-overflow: ellipsis;
        box-sizing: border-box;
        overflow: hidden;
        white-space: nowrap;
        span {
          box-sizing: border-box;
          overflow: hidden;
          text-overflow: ellipsis;
          line-height: 26px;
          color: rgb(77, 77, 77);
        }
      }
    }
    .total {
      margin-top: 20px;
      min-height: 140px;
      border-radius: 6px;
      padding: 15px;
      .visit_Time {
        display: flex;
        padding-top: 15px;
        font-size: 13px;
        font-weight: 500;
        line-height: 13px;
        line-height: 20px;
        color: #2c7be5;
        .firstTime {
          width: 100%;
          text-align: left;
        }
        .lastTime {
          width: 100%;
          text-align: left;
        }
        .detailTime {
          padding-top: 5px;
        }
      }
      .total-head {
        line-height: 20px;
        color: rgb(77, 77, 77);
      }
    }
    .device {
      height: 76px;
      border-radius: 6px;
      padding: 15px;
      margin-top: 20px;
    }
    .describe {
      box-sizing: border-box;
      display: flex;
      line-height: 27px;
      color: rgb(77, 77, 77);
      .number {
        font-size: 18px;
        color: #2c7be5;
        font-weight: 500;
      }
    }
    .whereFrom {
      padding: 15px;
      box-sizing: border-box;
      margin-top: 20px;
      min-height: 50px;
      border-radius: 6px;
      display: flex;
      flex-direction: column;
    }
  }
  .tagBlock {
    padding: 15px;
    min-height: 170px;
    .tagList {
      display: flex;
      flex-wrap: wrap;
      box-sizing: border-box;
      width: 100%;
      .listItem {
        box-sizing: border-box;
        padding-right: 10px;
        font-size: 14px;
        line-height: 22px;
        margin-bottom: 10px;
        p {
          color: rgb(77, 77, 77);
        }
        span {
          color: #9b9b9b;
        }
      }
    }
  }
  .right-item {
    min-height: 500px;
    width: 50%;
    background-color: #edf2f9;
    padding-right: 20px;
    .device-label {
      font-size: 14px;
    }

    .right-head {
      display: flex;
      justify-content: space-between;
      .name {
        font-size: 13px;
        font-weight: 500;
        line-height: 31px;
        color: #4d4d4d;
      }
      .btnEvent {
        cursor: pointer;
        width: 54px;
        height: 21px;
        border: 1px solid #2c7be5;
        border-radius: 4px;
        font-size: 12px;
        font-weight: 400;
        line-height: 21px;
        text-align: center;
        color: #656d92;
      }
    }
    .warry-body {
      height: 830px;
      overflow-y: auto;
      overflow-x: hidden;
    }
    .right-body {
      // width: 501px;
      // height: 40x;
      .right_body-con {
        padding: 5px 15px;
        box-sizing: border-box;
        width: 100%;
        background-color: #fff;
        min-height: 101px;
        margin-bottom: 20px;
        border-radius: 5px;
        .right_body_title {
          min-height: 50px;
          line-height: 50px;
          display: flex;
          justify-content: space-between;
          .body-left {
            font-size: 15px;
            font-weight: 500px;
            color: #4d4d4d;
            line-height: 50px;
          }
          .body-right {
            font-size: 13px;
            color: #4d4d4d;
          }
        }
        .line {
          border-bottom: 1px solid #edf2f9;
          width: 100%;
        }
        .right_body_http {
          min-height: 50px;
          line-height: 13px;
          color: #2c7be5;
          font-size: 13px;
          text-align: right;
          position: relative;
          .right_ip {
            position: absolute;
            top: 10px;
            color: #4d4d4d;
            font-size: 13px;
          }
          .right_single_font {
            box-sizing: border-box;
            font-size: 13px;
            line-height: 28px;
            color: #4d4d4d;
            margin-top: 5px;
            margin-right: 5px;
          }
          .loadMore {
            box-sizing: border-box;
            padding-bottom: 20px;
            cursor: pointer;
            font-size: 12px;
            color: #4d4d4d;
            text-align: center;
          }
        }
      }
    }
  }
}
</style>
