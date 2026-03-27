<template>
  <div>
    <el-dialog
      :visible.sync="dialogVisible"
      width="600px"
      center
      title="预估人数"
    >
      <div v-if="fromType.typeName != '用户分群'">
        <el-table
          class="public-radius"
          :header-cell-style="{
            textAlign: 'center',
            background: '#f7fafe  ',
          }"
          :cell-style="{ textAlign: 'center' }"
          :data="tableData"
          style="width: 600px"
        >
          <el-table-column prop="name" :label="fromType.typeName">
          </el-table-column>
          <el-table-column prop="rate" label="预估人数/占比">
            <template slot-scope="{ row }">
              <div
                style="display: flex; justify-content: center; padding: 5px 0"
              >
                <div>{{ row.count }}</div>
                <div style="color: rgb(166 161 164)">
                  （{{ estimatePercent(row) }}%）
                </div>
              </div>
              <el-progress
                :show-text="false"
                :percentage="estimatePercent(row)"
                :color="customColor"
              ></el-progress>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <!-- 用户分群 -->
      <div v-else>
        <!-- 圆形波浪进度条外层元素 -->
        <div style="width: 100%; display: flex; justify-content: center">
          <div class="outSide_box">
            <div class="progress-box">
              <div class="progress" style="--progress: 0%"></div>
              <p class="number">0%</p>
            </div>
          </div>
        </div>

        <!-- <div id="groupPercent" style="width: 100%; height: 300px"></div> -->
        <div style="display: flex; margin-top: 20px">
          <div style="font-size: 13px">用户数：</div>
          <div style="font-size: 13px; color: #2c7be5">
            {{ esimate_group.count }}人
          </div>
        </div>
        <div style="display: flex; margin-top: 15px">
          <div style="font-size: 13px; display: flex; align-items: center">
            占全部用户数
            <el-popover
              placement="bottom-start"
              width="200"
              trigger="hover"
              class="popImg"
            >
              <div
                style="padding: 5px; font-size: 12px"
                v-html="$sharedText.allUserRate"
              ></div>
              <img
                slot="reference"
                style="width: 12px; margin: 2px 2px 0 2px"
                src="@/assets/images/question.png"
                alt=""
              /> </el-popover
            >：
          </div>
          <div style="font-size: 13px; color: #2c7be5">
            {{ progressValue }}%
          </div>
        </div>
        <!-- <div style="display: flex; flex-direction: column; align-items: center">
          <div style="position: relative; text-align: center; margin: 20px 0">
            <el-progress
              :width="150"
              type="circle"
              style=""
              :percentage="25"
              :show-text="true"
            >
            </el-progress>
            <div
              class="public-threeHead"
              style="
                line-height: 25px;
                position: absolute;
                top: 85px;
                left: 9px;
                transform: translate(50%, 0);
              "
            >
              占全部用户
            </div>
          </div>

          <div style="display: flex">
            <div class="public-threeHead" style="font-size: 13px">用户数：</div>
            <div class="public-threeHead" style="font-size: 13px">2366人</div>
          </div>
        </div> -->
        <!-- end -->
      </div>
    </el-dialog>
  </div>
</template>

<script>
import echarts from "echarts";
import { toNumber } from "lodash";
export default {
  data() {
    return {
      customColor: "#409eff",
      dialogVisible: false,
      tableData: [],
      fromType: { typeName: "" },
      progressValue: 0,
      esimate_group: {
        count: 0,
      },
    };
  },
  methods: {
    estimatePercent(row) {
      const percent = (row.count / row.totalTagged) * 100;
      if (isNaN(percent) && row.name == "全部") {
        return 100;
      } else if (isNaN(percent)) {
        return 0;
      } else {
        return toNumber(Number.isInteger(percent) ? percent : percent.toFixed(2));
      }
    },
    groupGauge() {
      var myChart = echarts.init(document.getElementById("groupPercent"));

      var percent = 75; // 设置百分比数据

      var option = {
        tooltip: {
          trigger: "item",
          formatter: function (params) {
            return (
              params.marker +
              "全部用户数占比：" +
              " (" +
              params.value.toFixed(2) +
              "%)"
            );
          },
        },
        grid: {
          left: "10%",
          right: "10%",
          top: "20%",
          bottom: "20%",
          containLabel: true, // 确保 label 被包含在 grid 区域内
        },
        series: [
          {
            type: "gauge",
            radius: "75%",
            detail: {
              formatter: "{value}%", // 格式化显示值
              // color: "#000", // 设置中心文本的颜色
            },
            // axisLine: {
            //   lineStyle: {
            //     width: 30, // 指针宽度
            //     color: new echarts.graphic.LinearGradient([
            //       { offset: 0, color: "#2c7be5" }, // 起始色（蓝色）
            //       // { offset: 1, color: "#4caf50" }, // 结束色（绿色）
            //     ]),
            //   },
            // },
            axisLine: {
              lineStyle: {
                width: 30, // 指针宽度
                color: [
                  // [0, 0.2, "#c0d7f7"], // 0.2以下的部分使用红色
                  // [0.2, 0.4, "#abcaf5"], // 0.2到0.8之间的部分使用黄色
                  // [0.4, 0.6, "#96bdf2"], // 0.2到0.8之间的部分使用黄色
                  [1, "#96bdf2"], // 0.2到0.8之间的部分使用黄色
                  // [0.8, 1, "#2c7be5"], // 0.8以上的部分使用绿色
                ],
              },
            },

            axisTick: {
              show: true,
              distance: -15,
              length: 5,
              splitNumber: 3,
            },
            // splitLine: {
            //   show: true,
            //   length: 10,
            //   distance: -30,
            //   lineStyle: {
            //     width: 2,
            //   },
            // },
            splitLine: {
              show: true,
              length: -8,
              lineStyle: {
                color: {
                  type: "linear",
                  x: 0,
                  y: 0,
                  x2: 0,
                  y2: 1,
                  colorStops: [
                    {
                      offset: 0,
                      color: "#c0d7f7", // 0% 处的颜色
                    },
                    {
                      offset: 0.5,
                      color: "#abcaf5", // 0% 处的颜色
                    },
                    {
                      offset: 1,
                      color: "#96bdf2", // 100% 处的颜色
                    },
                  ],
                  global: false, // 缺省为 false
                },
                width: 1,
              },
            },

            axisLabel: {
              distance: -25,
              color: "#286fce",
              fontSize: 12,
              show: true,
            },
            anchor: {
              show: true,
              showAbove: true,
              size: 25,
              itemStyle: {
                borderWidth: 10,
              },
            },
            title: {
              show: true,
              offsetCenter: ["0", "70%"],
              fontSize: 14,
              text: "全部",
            },
            pointer: {
              show: true,
            },
            data: [
              {
                value: percent,
              },
            ],
          },
        ],
      };

      myChart.setOption(option);
    },

    dialogEvent(data, fromType) {
      this.dialogVisible = true;
      this.tableData = data || [];
      this.fromType = fromType;
      this.$nextTick(() => {
        if (fromType.typeName == "用户分群") {
          if (this.tableData.length > 0) {
            this.esimate_group = this.tableData[0];
            const percent =
              (this.esimate_group.count / this.esimate_group.totalUser) * 100;
            this.progressValue = Number.isInteger(percent)
              ? percent
              : percent.toFixed(2);
          }
          const progress = document.querySelector(".progress");
          const number = document.querySelector(".number");
          // 进度值
          progress.style.setProperty(
            "--progress",
            `${this.progressValue == 0 ? -1 : this.progressValue}%`
          );
          // 更新进度数字
          number.textContent = `${this.progressValue}%`;
        }
      });
    },
  },
};
</script>

<style lang="scss" scoped>
::v-deep {
  .el-dialog {
    border-radius: 6px;
  }
  .el-dialog__footer {
    margin-left: 0 !important;
    width: 100%;
    display: flex;
    justify-content: center;
  }
}
.public-secondHead {
  border-bottom: 1px solid #e7e7e7;
  padding-bottom: 15px;
  margin-bottom: 15px;
}

/* 定一个旋转动画 用于实现波浪效果 */
@keyframes progressRotate {
  0% {
    transform: rotate(0deg);
  }

  100% {
    transform: rotate(360deg);
  }
}

/* 设置外层元素样式 */
.outSide_box {
  width: 206px;
  height: 206px;
  border-radius: 50%;
  background: #fff;
  border: 1px solid #d3e3fe;
  display: flex;
  justify-content: center;
  align-items: center;
}
.progress-box {
  position: relative;
  width: 200px;
  height: 200px;
  border-radius: 50%;
  background: #fff;
  overflow: hidden;
  // border: 1px solid #d3e3fe;
}

/* 设置进度条样式 */
.progress {
  position: absolute;
  top: calc(100% - var(--progress));
  left: 50%;
  transform: translateX(-50%);
  z-index: 9;
  width: 200%;
  height: 200%;
  border-radius: 47%;
  background: #6495ed;
  animation: progressRotate 5s linear infinite;
  animation-composition: add;
}
.number {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  z-index: 10;
  margin: 0;
  color: #151515;
  font-size: 20px;
}
</style>
