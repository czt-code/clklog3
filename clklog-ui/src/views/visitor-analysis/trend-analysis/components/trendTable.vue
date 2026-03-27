<template>
  <div class="chartsIcon public-table-block public-hoverItem">
    <div class="public-firstHead">趋势分析</div>
    <flowPoint ref="flowPoint" @flowPoint="flowPoint"></flowPoint>
    <div>
      <div class="public-Table-minHeight" v-show="!dateFlag">
        <el-table
          class="public-radius"
          :header-cell-style="{ textAlign: 'center', background: '#f7fafe ' }"
          :cell-style="{ textAlign: 'center' }"
          :data="
            flowTableList.slice(
              (currentPage - 1) * pageSize,
              currentPage * pageSize
            )
          "
          @sort-change="sortChange($event)"
          border
          style="width: 100%"
        >
          <el-table-column label="时间" sortable="custom" prop="statTime">
            <template slot-scope="scope">
              <div style="display: flex; justify-content: center">
                {{ scope.row.statTime }}
                <div v-if="scope.row.statTime">
                  {{ timeType == "hour" ? "时" : "" }}
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="date" label="流量基础指标" width="150">
            <el-table-column
              v-if="pv"
              prop="pv"
              label="浏览量"
              sortable="custom"
            />
            <el-table-column
              v-if="pvRate"
              prop="pvRate"
              label="浏览量占比"
              sortable="custom"
            >
              <template slot-scope="scope">
                {{ percentageFun(scope.row.pvRate) }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="visitCount"
              prop="visitCount"
              label="访问次数"
              sortable="custom"
            />
            <el-table-column
              v-if="uv"
              prop="uv"
              label="访客数"
              sortable="custom"
            />
            <el-table-column
              v-if="newUv"
              prop="newUv"
              label="新访客数"
              sortable="custom"
            />
            <el-table-column
              v-if="newUvRate"
              prop="newUvRate"
              label="新访客数占比"
              sortable="custom"
            >
              <template slot-scope="scope">
                {{ percentageFun(scope.row.newUvRate) }}
              </template>
            </el-table-column>

            <el-table-column
              v-if="ipCount"
              prop="ipCount"
              label="IP数"
              sortable="custom"
            />
          </el-table-column>
          <el-table-column prop="date" label="流量质量指标" width="150">
            <el-table-column
              v-if="bounceRate"
              prop="bounceRate"
              label="跳出率"
              sortable="custom"
            >
              <template slot-scope="scope">
                {{ percentageFun(scope.row.bounceRate) }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="avgVisitTime"
              label="平均访问时长"
              sortable="custom"
              prop="avgVisitTime"
            >
              <template slot-scope="scope">
                {{ avgTimeEvent(scope.row.avgVisitTime) }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="avgPv"
              prop="avgPv"
              label="平均访问页数"
              sortable="custom"
            >
              <template slot-scope="scope">
                {{ averageRulesEvent(scope.row.avgPv) }}
              </template>
            </el-table-column>
          </el-table-column>
        </el-table>
      </div>
      <!-- 对比状态 -->
      <div class="public-Table-minHeight" v-show="dateFlag">
        <el-table
          class="public-radius"
          :header-cell-style="{ textAlign: 'center', background: '#f7fafe ' }"
          :cell-style="tableHeaderColor"
          :data="
            constrastTableList.slice(
              (currentPageY - 1) * pageSizeY,
              currentPageY * pageSizeY
            )
          "
          @sort-change="sortChange($event)"
          border
          style="width: 100%"
        >
          <el-table-column label="时间" width="300px">
            <template slot-scope="scope">
              <div v-if="timeType == 'hour'">
                <div class="setSpace" style="display: flex">
                  {{ scope.row.dateTime }}
                  <div style="margin-left: 15px">
                    {{ scope.row.statTime || 0 }}
                    {{ timeType == "hour" ? "时" : "" }}
                  </div>
                </div>
                <div class="setSpace" style="display: flex">
                  {{ scope.row.children.dateTime }}
                  <div style="margin-left: 15px">
                    {{ scope.row.statTime || 0 }}
                    {{ timeType == "hour" ? "时" : "" }}
                  </div>
                </div>
                <div class="setSpace" style="margin-bottom: 0">变化率</div>
              </div>
              <div v-else>
                <div class="setSpace">
                  {{ scope.row.statTime || 0 }}
                  {{ timeType == "hour" ? "时" : "" }}
                </div>
                <div class="setSpace">
                  {{ scope.row.children.statTime || 0 }}
                  {{ timeType == "hour" ? "时" : "" }}
                </div>
                <div class="setSpace" style="margin-bottom: 0">变化率</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="date" label="流量基础指标">
            <el-table-column v-if="pv" label="浏览量">
              <template slot-scope="scope">
                <div class="setBody setTr">{{ scope.row.pv || 0 }}</div>
                <div class="setBody">{{ scope.row.children.pv || 0 }}</div>
                <div class="setBody">
                  {{ changeRateEvent(scope.row.pv, scope.row.children.pv) }}%
                </div>
              </template>
            </el-table-column>
            <el-table-column v-if="pvRate" prop="pvRate" label="浏览量占比">
              <template slot-scope="scope">
                <div class="setBody setTr">
                  {{ scope.row.pvRate | percenTable }}
                </div>
                <div class="setBody">
                  {{ scope.row.children.pvRate | percenTable }}
                </div>
                <div class="setBody">
                  {{
                    changeRateEvent(
                      scope.row.pvRate,
                      scope.row.children.pvRate
                    )
                  }}%
                </div>
              </template>
            </el-table-column>
            <el-table-column
              v-if="visitCount"
              prop="visitCount"
              label="访问次数"
            >
              <template slot-scope="scope">
                <div class="setBody setTr">{{ scope.row.visitCount }}</div>
                <div class="setBody">{{ scope.row.children.visitCount }}</div>
                <div class="setBody">
                  {{
                    changeRateEvent(
                      scope.row.visitCount,
                      scope.row.children.visitCount
                    )
                  }}%
                </div>
              </template>
            </el-table-column>
            <el-table-column v-if="uv" prop="uv" label="访客数">
              <template slot-scope="scope">
                <div class="setBody setTr">{{ scope.row.uv }}</div>
                <div class="setBody">{{ scope.row.children.uv }}</div>
                <div class="setBody">
                  {{ changeRateEvent(scope.row.uv, scope.row.children.uv) }}%
                </div>
              </template>
            </el-table-column>
            <el-table-column v-if="newUv" prop="newUv" label="新访客数">
              <template slot-scope="scope">
                <div class="setBody setTr">{{ scope.row.newUv }}</div>
                <div class="setBody">{{ scope.row.children.newUv }}</div>
                <div class="setBody">
                  {{
                    changeRateEvent(scope.row.newUv, scope.row.children.newUv)
                  }}%
                </div>
              </template>
            </el-table-column>
            <el-table-column
              v-if="newUvRate"
              prop="newUvRate"
              label="新访客数占比"
            >
              <template slot-scope="scope">
                <div class="setBody setTr">
                  {{ scope.row.newUvRate | percenTable }}
                </div>
                <div class="setBody">
                  {{ scope.row.children.newUvRate | percenTable }}
                </div>
                <div class="setBody">
                  {{
                    changeRateEvent(
                      scope.row.newUvRate,
                      scope.row.children.newUvRate
                    )
                  }}%
                </div>
              </template>
            </el-table-column>

            <el-table-column v-if="ipCount" prop="ipCount" label="IP数">
              <template slot-scope="scope">
                <div class="setBody setTr">{{ scope.row.ipCount }}</div>
                <div class="setBody">{{ scope.row.children.ipCount }}</div>
                <div class="setBody">
                  {{
                    changeRateEvent(
                      scope.row.ipCount,
                      scope.row.children.ipCount
                    )
                  }}%
                </div>
              </template>
            </el-table-column>
          </el-table-column>
          <el-table-column prop="date" label="流量质量指标">
            <el-table-column v-if="bounceRate" prop="bounceRate" label="跳出率">
              <template slot-scope="scope">
                <div class="setBody setTr">
                  {{ scope.row.bounceRate | percenTable }}
                </div>
                <div class="setBody">
                  {{ scope.row.children.bounceRate | percenTable }}
                </div>
                <div class="setBody">
                  {{
                    changeRateEvent(
                      scope.row.bounceRate,
                      scope.row.children.bounceRate
                    )
                  }}%
                </div>
              </template>
            </el-table-column>
            <el-table-column
              v-if="avgVisitTime"
              label="平均访问时长"
              prop="avgVisitTime"
            >
              <template slot-scope="scope">
                <div class="setBody setTr">
                  {{ scope.row.avgVisitTime | formatTimeTable }}
                </div>
                <div class="setBody">
                  {{ scope.row.children.avgVisitTime | formatTimeTable }}
                </div>
                <div class="setBody">
                  {{
                    changeRateEvent(
                      scope.row.avgVisitTime,
                      scope.row.children.avgVisitTime
                    )
                  }}%
                </div>
              </template>
            </el-table-column>
            <el-table-column v-if="avgPv" label="平均访问页数">
              <template slot-scope="scope">
                <div class="setBody setTr">
                  {{ scope.row.avgPv | averageRulesTable }}
                </div>
                <div class="setBody">
                  {{ scope.row.children.avgPv | averageRulesTable }}
                </div>
                <div class="setBody">
                  {{
                    changeRateEvent(scope.row.avgPv, scope.row.children.avgPv)
                  }}%
                </div>
              </template>
            </el-table-column>
          </el-table-column>
        </el-table>
      </div>
    </div>
    <div class="block" v-if="!dateFlag">
      <el-pagination
        next-text="下一页"
        :current-page="currentPage"
        :page-sizes="[10, 20, 30, 40]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    <div class="block" v-if="dateFlag">
      <el-pagination
        next-text="下一页"
        :current-page="currentPageY"
        :page-sizes="[10, 20, 30, 40]"
        :page-size="pageSizeY"
        layout="total, sizes, prev, pager, next, jumper"
        :total="totalY"
        @size-change="handleSizeChangeY"
        @current-change="handleCurrentChangeY"
      />
    </div>
  </div>
</template>

<script>
import flowPoint from "@/components/flowPoint/index";
import { percentage, averageRules } from "@/utils/percent";
import { formatTime } from "@/utils/format";
import { copyObj } from "@/utils/copy";
export default {
  components: { flowPoint },
  data() {
    return {
      flowTableList: [],
      pv: false,
      visitCount: false,
      newUv: false,
      uv: false,
      ipCount: false,
      avgPv: false,
      avgVisitTime: false,
      bounceRate: false,
      pvRate: false,
      newUvRate: false,
      mergedArr: [],

      currentPage: 1,
      total: 0,
      pageSize: 30,
      // 分页2
      currentPageY: 1,
      totalY: 0,
      pageSizeY: 10,

      timeType: null,
      current: {
        sortName: "",
        sortOrder: "",
      },
      dateFlag: null,
      constrastTableList: [],
    };
  },
  mounted() {},
  methods: {
    changeRateEvent(x, y) {
      if (x || y) {
        let a = ((y - x) / (x || 1)).toFixed(4);
        return (a * 100).toFixed(2);
      } else {
        return 0;
      }
    },
    getIndex($index) {
      return (this.currentPage - 1) * this.pageSize + $index + 1;
    },
    tableHeaderColor({ row, column, rowIndex, columnIndex }) {
      if (columnIndex === 0) {
        return "text-align:left";
      } else {
        return "text-align:center";
      }
    },
    // 处理table 接口对比事件
    apiDetailList(val, commonParams, dateFlag) {
      this.dateFlag = dateFlag;
      this.timeType = commonParams.timeType;
      let time = commonParams.timeType;
      if (dateFlag) {
        if (val[0].length > val[1].length) {
          val[1].push({
            statTime: 0,
            pv: 0,
            uv: 0,
            visitCount: 0,
            ipCount: 0,
            bounceRate: 0,
          });
        } else if (val[0].length < val[1].length) {
          val[0].push({
            statTime: 0,
            pv: 0,
            uv: 0,
            visitCount: 0,
            ipCount: 0,
            bounceRate: 0,
          });
        }
        let dateTime = val[0].dateTime.split("~");
        let dateTime2 = val[1].dateTime.split("~");
        let a = new Date(dateTime[0]).getTime();
        let b = new Date(dateTime2[0]).getTime();
        if (a >= b) {
          val = val.reverse();
        }
        for (let i = 0; i < val[0].length; i++) {
          for (let j = 0; j < val[1].length; j++) {
            if (i == j) {
              val[0][i].children = val[1][j];
            }
          }
        }
        this.constrastTableList = copyObj(val[0]).reverse();
        this.totalY = this.constrastTableList.length;
      } else if (!dateFlag) {
        this.currentPage = 1;
        this.$nextTick(() => {
          this.flowTableList = val;
          if (this.current.sortName && this.current.sortName == "statTime") {
            if (this.current.sortOrder == "descending") {
              this.flowTableList = this.flowTableList;
            }
          }
          let toDateTime = this.$options.filters.formatDateToday();

          if (
            time == "hour" &&
            commonParams.endTime == commonParams.startTime &&
            commonParams.startTime == toDateTime
          ) {
            let currentHout = this.$options.filters.getCurrentHour();
            let newArray = copyObj(val).reverse();
            // const index = newArray.findIndex(
            //   (item) => item.statTime == currentHout
            // );
            // const result = index !== -1 ? newArray.slice(index) : [];
            // this.flowTableList = result;
            this.flowTableList = newArray;
          } else {
            this.flowTableList = val.reverse();
          }
          if (this.current.sortName && this.current.sortName == "statTime") {
            if (this.current.sortOrder == "descending") {
              this.flowTableList = this.flowTableList.reverse();
            }
          }
          this.total = this.flowTableList.length;

          this.ascDscEvent();
        });
      }
    },
    avgTimeEvent(val) {
      return formatTime(Math.floor(val));
    },

    sortChange(e) {
      if (e.order && e.order == "ascending") {
        // 降序
        this.current.sortName = e.prop;
        this.current.sortOrder = "ascending";
      } else if (e.order && e.order == "descending") {
        // 升序
        this.current.sortName = e.prop;
        this.current.sortOrder = "descending";
      } else {
        this.current.sortName = null;
        this.current.sortOrder = null;
        this.$emit("currentPage");
      }
      if (this.current.sortName == "statTime") {
        this.$emit("currentPage");
      }
      this.ascDscEvent();
    },
    ascDscEvent() {
      let nameAttr = this.current.sortName;
      if (nameAttr && this.current.sortOrder === "ascending") {
        this.flowTableList = this.flowTableList.sort(function (a, b) {
          return a[nameAttr] - b[nameAttr];
        });
      } else if (nameAttr && this.current.sortOrder === "descending") {
        this.flowTableList = this.flowTableList.sort(function (a, b) {
          return b[nameAttr] - a[nameAttr];
        });
      }
    },
    sortFun(attr, rev) {
      if (rev == undefined) {
        rev = 1;
      } else {
        rev = rev ? 1 : -1;
      }
      return function (a, b) {
        a = a[attr];
        b = b[attr];
        if (a < b) {
          return rev * -1;
        }
        if (a > b) {
          return rev * 1;
        }
        return 0;
      };
    },
    flowPoint(val) {
      if (val.length > 0) {
        if (val.includes("pv")) {
          this.pv = true;
        } else {
          this.pv = false;
        }
        if (val.includes("visitCount")) {
          this.visitCount = true;
        } else {
          this.visitCount = false;
        }
        if (val.includes("newUv")) {
          this.newUv = true;
        } else {
          this.newUv = false;
        }
        if (val.includes("uv")) {
          this.uv = true;
        } else {
          this.uv = false;
        }
        if (val.includes("ipCount")) {
          this.ipCount = true;
        } else {
          this.ipCount = false;
        }
        if (val.includes("avgPv")) {
          this.avgPv = true;
        } else {
          this.avgPv = false;
        }
        if (val.includes("avgVisitTime")) {
          this.avgVisitTime = true;
        } else {
          this.avgVisitTime = false;
        }
        if (val.includes("bounceRate")) {
          this.bounceRate = true;
        } else {
          this.bounceRate = false;
        }
        if (val.includes("pvRate")) {
          this.pvRate = true;
        } else {
          this.pvRate = false;
        }
        if (val.includes("newUvRate")) {
          this.newUvRate = true;
        } else {
          this.newUvRate = false;
        }
      }
    },
    averageRulesEvent(num) {
      return averageRules(num);
    },
    percentageFun(val) {
      if (val == 0) {
        return 0;
      } else {
        return percentage(val);
      }
    },

    handleSizeChange(val) {
      this.currentPage = 1;
      this.pageSize = val;
    },
    handleCurrentChange(val) {
      this.currentPage = val;
    },
    handleSizeChangeY(val) {
      this.currentPageY = 1;
      this.pageSizeY = val;
    },
    handleCurrentChangeY(val) {
      this.currentPageY = val;
    },
  },
};
</script>
<style lang="scss" scoped>
::v-deep {
  @import "~@/styles/components/el-checkbox.scss";
  @import "~@/styles/components/el-pagination.scss";
}
.setSpace {
  margin-bottom: 8px;
  margin-left: 25px;
}
.setBody {
  margin-bottom: 8px;
}
</style>
