<template>
  <div class="chartsIcon public-hoverItem">
    <div class="public-firstHead">地域分析</div>
    <flowPoint ref="flowPoint" @flowPoint="flowPoint"></flowPoint>
    <div v-show="!dateFlag">
      <div class="public-Table-minHeight">
        <el-table
          class="public-radius"
          :data="tableDetailList"
          border
          :header-cell-style="{ textAlign: 'center', background: '#f7fafe ' }"
          :cell-style="{ textAlign: 'center' }"
          @sort-change="sortChange($event)"
        >
          <el-table-column label="序号" type="index" width="80" align="center">
            <template slot-scope="scope">
              <span v-text="getIndex(scope.$index)"> </span>
            </template>
          </el-table-column>
          <el-table-column prop="province" label="地域" width="200">
            <template slot-scope="{ row }">
              <div
                style="
                  display: flex;
                  justify-content: center;
                  position: relative;
                "
              >
                <div style="text-align: center">{{ row.province }}</div>
                
                <img
                  v-if="activeMap == 'province'"
                  src="@/assets/images/showFlag.png"
                  style="
                    width: 13px;
                    height: 13px;
                    position: absolute;
                    right: 0;
                    cursor: pointer;
                  "
                  @click="regionalDialogEvent(row)"
                />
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
            />
            <el-table-column
              v-if="visit"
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
            />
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
            />
            <el-table-column
              v-if="avgVisitTime"
              prop="avgVisitTime"
              label="平均访问时长"
              sortable="custom"
            />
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
      <div class="block">
        <el-pagination
          next-text="下一页"
          :current-page.sync="currentPage"
          :page-sizes="[10, 20, 30, 40]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- 有对比 -->
    <div v-show="dateFlag">
      <div class="public-Table-minHeight">
        <el-table
          class="public-radius"
          :data="compareTableList"
          border
          :header-cell-style="{ textAlign: 'center', background: '#f7fafe ' }"
          :cell-style="{ textAlign: 'center' }"
        >
          <el-table-column label="序号" type="index" width="80" align="center">
            <template slot-scope="scope">
              <span v-text="getIndexCompare(scope.$index)"> </span>
            </template>
          </el-table-column>
          <el-table-column
            :show-overflow-tooltip="true"
            label="地域"
            width="200"
          >
            <template slot-scope="{ row }">
              <div class="setBody" v-if="activeMap == 'province'">
                {{ row.province }}
                <img
                  src="@/assets/images/showFlag.png"
                  style="
                    width: 13px;
                    height: 13px;
                    position: absolute;
                    right: 0;
                    cursor: pointer;
                    margin-right: 15px;
                  "
                  @click="regionalDialogEvent(row)"
                />
              </div>
              <div class="setBody" v-else>{{ row.country }}</div>
              <div class="setBody">{{ row.compareTiem }}</div>
              <div class="setBody">{{ row.startTime }}</div>
              <div class="setBody">变化率</div>
            </template>
          </el-table-column>

          <el-table-column prop="date" label="流量基础指标" width="150">
            <el-table-column v-if="pv" label="浏览量">
              <template slot-scope="{ row }">
                <div class="setBody setTr">{{ row.rows[0].pv }}</div>
                <div class="setBody">{{ row.rows[1].pv }}</div>
                <div class="setBody">
                  {{ changeRateEvent(row.rows[0].pv, row.rows[1].pv) }}%
                </div>
              </template>
            </el-table-column>
            <el-table-column v-if="pvRate" prop="pvRate" label="浏览量占比">
              <template slot-scope="{ row }">
                <div class="setBody setTr">
                  {{ row.rows[0].pvRate | percenTable }}
                </div>
                <div class="setBody">
                  {{ row.rows[1].pvRate | percenTable }}
                </div>
                <div class="setBody">
                  {{ changeRateEvent(row.rows[0].pvRate, row.rows[1].pvRate) }}%
                </div>
              </template>
            </el-table-column>
            <el-table-column v-if="visit" prop="visitCount" label="访问次数">
              <template slot-scope="{ row }">
                <div class="setBody setTr">
                  {{ row.rows[0].visitCount }}
                </div>
                <div class="setBody">
                  {{ row.rows[1].visitCount }}
                </div>
                <div class="setBody">
                  {{
                    changeRateEvent(
                      row.rows[0].visitCount,
                      row.rows[1].visitCount
                    )
                  }}%
                </div>
              </template>
            </el-table-column>
            <el-table-column v-if="uv" prop="uv" label="访客数">
              <template slot-scope="{ row }">
                <div class="setBody setTr">
                  {{ row.rows[0].uv }}
                </div>
                <div class="setBody">
                  {{ row.rows[1].uv }}
                </div>
                <div class="setBody">
                  {{ changeRateEvent(row.rows[0].uv, row.rows[1].uv) }}%
                </div>
              </template>
            </el-table-column>
            <el-table-column v-if="newUv" prop="newUv" label="新访客数">
              <template slot-scope="{ row }">
                <div class="setBody setTr">
                  {{ row.rows[0].newUv }}
                </div>
                <div class="setBody">
                  {{ row.rows[1].newUv }}
                </div>
                <div class="setBody">
                  {{ changeRateEvent(row.rows[0].newUv, row.rows[1].newUv) }}%
                </div>
              </template>
            </el-table-column>

            <el-table-column
              v-if="newUvRate"
              prop="newUvRate"
              label="新访客数占比"
            >
              <template slot-scope="{ row }">
                <div class="setBody setTr">
                  {{ row.rows[0].newUvRate | percenTable }}
                </div>
                <div class="setBody">
                  {{ row.rows[1].newUvRate | percenTable }}
                </div>
                <div class="setBody">
                  {{
                    changeRateEvent(
                      row.rows[0].newUvRate,
                      row.rows[1].newUvRate
                    )
                  }}%
                </div>
              </template>
            </el-table-column>
            <el-table-column v-if="ipCount" prop="ipCount" label="IP数">
              <template slot-scope="{ row }">
                <div class="setBody setTr">
                  {{ row.rows[0].ipCount }}
                </div>
                <div class="setBody">
                  {{ row.rows[1].ipCount }}
                </div>
                <div class="setBody">
                  {{
                    changeRateEvent(row.rows[0].ipCount, row.rows[1].ipCount)
                  }}%
                </div>
              </template>
            </el-table-column>
          </el-table-column>
          <el-table-column prop="date" label="流量质量指标" width="150">
            <el-table-column v-if="bounceRate" prop="bounceRate" label="跳出率">
              <template slot-scope="{ row }">
                <div class="setBody setTr">
                  {{ row.rows[0].bounceRate }}
                </div>
                <div class="setBody">
                  {{ row.rows[1].bounceRate }}
                </div>
                <div class="setBody">
                  {{
                    changeRateEvent(
                      row.rows[0].bounceRate,
                      row.rows[1].bounceRate
                    )
                  }}%
                </div>
              </template>
            </el-table-column>
            <el-table-column
              v-if="avgVisitTime"
              prop="avgVisitTime"
              label="平均访问时长"
            >
              <template slot-scope="{ row }">
                <div class="setBody setTr">
                  {{ row.rows[0].avgVisitTime }}
                </div>
                <div class="setBody">
                  {{ row.rows[1].avgVisitTime }}
                </div>
                <div class="setBody">
                  {{
                    changeRateEvent(
                      row.rows[0].avgVisitTime,
                      row.rows[1].avgVisitTime
                    )
                  }}%
                </div>
              </template>
            </el-table-column>
            <el-table-column v-if="avgPv" prop="avgPv" label="平均访问页数">
              <template slot-scope="{ row }">
                <div class="setBody setTr">
                  {{ row.rows[0].avgPv | averageRules }}
                </div>
                <div class="setBody">
                  {{ row.rows[1].avgPv | averageRules }}
                </div>
                <div class="setBody">
                  {{ changeRateEvent(row.rows[0].avgPv, row.rows[1].avgPv) }}%
                </div>
              </template>
            </el-table-column>
          </el-table-column>
        </el-table>
      </div>
      <div class="block">
        <el-pagination
          next-text="下一页"
          :current-page.sync="compareCrrentPage"
          :page-sizes="[10, 20, 30, 40]"
          :page-size="comparePageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="compareTotal"
          @size-change="handleSizeChangePare"
          @current-change="handleCurrentChangePare"
        />
      </div>
    </div>
    <regional-dialog ref="regionalDialog"></regional-dialog>
  </div>
</template>

<script>
import { percentage, averageRules } from "@/utils/percent";
import { formatTime } from "@/utils/format";
import flowPoint from "@/components/flowPoint/index";
import regionalDialog from "../custom-dialog/regional";
export default {
  components: { flowPoint, regionalDialog },

  data() {
    return {
      // 对比分页处理
      commonParams:{},
      compareCrrentPage: 1,
      compareTotal: 0,
      comparePageSize: 10,

      activeMap: "province",
      currentPage: 1,
      tableDetailList: [],
      total: 0,
      pageSize: 10,
      flowTableList: [],
      channelList: ["pv", "visit", "newUvRate", "pvRate"],
      flowQuality: ["avgPv"],
      pv: false,
      visit: false,
      newUv: false,
      uv: false,
      ipCount: false,
      avgPv: false,
      avgVisitTime: false,
      bounceRate: false,
      pvRate: false,
      newUvRate: false,
      mergedArr: [],
      current: {
        size: 10,
        page: 1,
        sortName: null,
        sortOrder: null,
      },
      dateFlag: null,
      compareTableList: [],
    };
  },
  methods: {
    initParamsEvent(params){
      this.commonParams = params;
    },
    regionalDialogEvent(row) {
      this.$refs.regionalDialog.openingEvent(row,this.commonParams)
    },
    changeRateEvent(x, y) {
      if (x || y) {
        let a = ((y - x) / (x || 1)).toFixed(4);
        return (a * 100).toFixed(2);
      } else {
        return 0;
      }
    },
    averageRulesEvent(num) {
      return averageRules(num);
    },
    getIndex($index) {
      return (this.currentPage - 1) * this.pageSize + $index + 1;
    },
    getIndexCompare($index) {
      return (this.compareCrrentPage - 1) * this.comparePageSize + $index + 1;
    },
    sortChange(e) {
      if (e.order && e.order == "ascending") {
        // 降序
        this.current.sortName = e.prop;
        this.current.sortOrder = "asc";
        this.$emit("currentPage", this.current);
      } else if (e.order && e.order == "descending") {
        // 升序
        this.current.sortName = e.prop;
        this.current.sortOrder = "desc";
        this.$emit("currentPage", this.current);
      } else {
        this.current.sortName = null;
        this.current.sortOrder = null;
        this.$emit("currentPage", this.current);
      }
    },
    initCurrentPage() {
      this.currentPage = 1;
      this.comparePageSize = 10;
      this.compareCrrentPage = 1;
      this.pageSize = 10;
    },
    handleSizeChange(val) {
      this.current.size = val;
      this.$emit("currentPage", this.current);
    },
    handleCurrentChange(val) {
      this.current.page = val;
      this.$emit("currentPage", this.current);
    },
    // 对比分页
    handleSizeChangePare(val) {
      // compareCrrentPage:1,
      // compareTotal:0,
      // comparePageSize:10,
      this.comparePageSize = val;
      let current = {
        pageSize: this.comparePageSize,
        pageNum: this.compareCrrentPage,
      };
      this.$emit("currentPage", current, true);
    },
    handleCurrentChangePare(val) {
      this.compareCrrentPage = val;
      let current = {
        pageSize: this.comparePageSize,
        pageNum: this.compareCrrentPage,
      };
      this.$emit("currentPage", current, true);
    },
    getDetailList(res, dateFlag, activeMap) {
      
      this.activeMap = activeMap; //按类型对比事件
      this.dateFlag = dateFlag;
      if (this.dateFlag) {
        // 对比事件
        this.compareTableList = res.rows;
        this.compareTotal = res.total;
      } else {
        // 没有对比
        this.tableDetailList = res.rows;
        this.total = res.total;
        this.tableDetailList.map((item) => {
          if (item.bounceRate) {
            item.bounceRate = percentage(item.bounceRate);
          }
          if (item.newUvRate) {
            item.newUvRate = percentage(item.newUvRate);
          }
          if (item.pvRate) {
            item.pvRate = percentage(item.pvRate);
          }
          if (item.country && !item.province) {
            item.province = item.country;
          }
          if (
            item.province == "未知省份" &&
            item.country &&
            item.country != "中国"
          ) {
            item.province = item.country + "-" + item.province;
          }

          if (item.avgVisitTime || item.avgVisitTime == 0) {
            item.avgVisitTime = formatTime(Math.floor(item.avgVisitTime));
          }
        });
      }
    },
    flowPoint(val) {
      if (val.length > 0) {
        if (val.includes("pv")) {
          this.pv = true;
        } else {
          this.pv = false;
        }
        if (val.includes("visitCount")) {
          this.visit = true;
        } else {
          this.visit = false;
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
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  @import "~@/styles/components/el-checkbox.scss";
  @import "~@/styles/components/el-pagination.scss";
}
.setTr {
  margin-top: 25px;
}
.setSpace {
  margin-bottom: 8px;
  margin-left: 25px;
}
.setBody {
  margin-bottom: 8px;
}
.chartsIcon {
  box-sizing: border-box;
  padding-top: 1px;
  min-height: 461px;
  background: #fff;
  border-radius: 6px;
  padding: 22px;
}
</style>
