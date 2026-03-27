<template>
  <div>
    <div class="bid-list-page" v-if="byAreaAnaly">
      <div class="bid-list-header">
        <div class="header-name w156" v-if="dateFlag"></div>
        <div class="header-name w156">
          浏览量
          <div class="parentPosition">
          <el-popover
            placement="bottom-start"
            width="200"
            trigger="hover"
            class="popImg"
          >
          <div v-html="$sharedText.pv" style="padding: 5px; font-size: 12px">
            </div>
            <img
              slot="reference"
              class="icon-question"
              src="@/assets/images/question.png"
              alt=""
            />
          </el-popover>
          </div>
        </div>
        <div class="header-name w156">
          访问次数
          <div class="parentPosition">
          <el-popover
            placement="bottom-start"
            width="200"
            trigger="hover"
            class="popImg"
          >
           <div v-html="$sharedText.visitCount" style="padding: 5px; font-size: 12px">
            </div>
            <img
              slot="reference"
              class="icon-question"
              src="@/assets/images/question.png"
              alt=""
            />
          </el-popover>
          </div>
        </div>
        <div class="header-name w156">
          访客数
          <div class="parentPosition">
          <el-popover
            placement="bottom-start"
            width="200"
            trigger="hover"
            class="popImg"
          >
            <div v-html="$sharedText.uv" style="padding: 5px; font-size: 12px">
            </div>
            <img
              slot="reference"
              class="icon-question"
              src="@/assets/images/question.png"
              alt=""
            />
          </el-popover>
          </div>
        </div>
        <div class="header-name w156">
          IP数
          <div class="parentPosition">
          <el-popover
            placement="bottom-start"
            width="200"
            trigger="hover"
            class="popImg"
          >
            <div v-html="$sharedText.ip" style="padding: 5px; font-size: 12px">
            </div>
            <img
              slot="reference"
              class="icon-question"
              src="@/assets/images/question.png"
              alt=""
            />
          </el-popover>
          </div>
        </div>
        <div class="header-name w156">
          平均访问页数
          <div class="parentPosition">
          <el-popover
            placement="bottom-start"
            width="200"
            trigger="hover"
            class="popImg"
          >
            <div v-html="$sharedText.avgPv" style="padding: 5px; font-size: 12px">
            </div>
            <img
              slot="reference"
              class="icon-question"
              src="@/assets/images/question.png"
              alt=""
            />
          </el-popover>
          </div>
        </div>
        <div class="header-name w156">
          平均访问时长
          <div class="parentPosition">
          <el-popover
            placement="bottom-start"
            width="200"
            trigger="hover"
            class="popImg"
          >
            <div v-html="$sharedText.avgVisitTime" style="padding: 5px; font-size: 12px">
            </div>
            <img
              slot="reference"
              class="icon-question"
              src="@/assets/images/question.png"
              alt=""
            />
          </el-popover>
          </div>
        </div>
        <div class="header-name w156">
          跳出率
          <div class="parentPosition">
          <el-popover
            placement="bottom-start"
            width="200"
            trigger="hover"
            class="popImg"
          >
            <div v-html="$sharedText.bounceRate" style="padding: 5px; font-size: 12px">
            </div>
            <img
              slot="reference"
              class="icon-question"
              src="@/assets/images/question.png"
              alt=""
            />
          </el-popover>
          </div>
        </div>
      </div>
      <div
        class="bid-list-record"
        style="display: flex; flex-direction: column"
      >
        <div
          class="bid-list-item w158"
          v-for="(item, index) in originData"
          :key="index"
        >
          <p
            v-if="dateFlag"
            style="
              font-size: 12px;
              font-weight: 400;
              line-height: 14px;
              color: #4d4d4d;
            "
          >
            {{ item.dateTime || "--" }}
          </p>
          <p :class="{ first: index == 0, second: index != 0 }">
            {{ item.pv || "--" }}
          </p>
          <p :class="{ first: index == 0, second: index != 0 }">
            {{ item.visitCount || "--" }}
          </p>
          <p :class="{ first: index == 0, second: index != 0 }">
            {{ item.uv || "--" }}
          </p>
          <p :class="{ first: index == 0, second: index != 0 }">
            {{ item.ipCount || "--" }}
          </p>
          <p :class="{ first: index == 0, second: index != 0 }">
            {{ item.avgPv | averageRules }}
          </p>
          <p :class="{ first: index == 0, second: index != 0 }">
            {{ item.avgVisitTime | formatTime }}
          </p>
          <p
            :style="
              index != 0
                ? ' color : #4D4D4D;font-size: 13px;'
                : 'color:#2C7BE5;'
            "
          >
            {{ percentageFun(item.bounceRate) }}
          </p>
        </div>
      </div>
      <!-- 变化概率 -->
      <div
        class="bid-list-record"
        style="display: flex; flex-direction: column"
        v-if="dateFlag"
      >
        <div class="bid-list-item w158">
          <p
            style="
              font-size: 12px;
              font-weight: 400;
              line-height: 14px;
              color: #4d4d4d;
              text-align: left;
            "
          >
            变化率
          </p>
          <p class="second">
            {{ changeRateEvent(originData[0].pv, originData[1].pv) }}%
            <img
              v-show="changeRateEvent(originData[0].pv, originData[1].pv) < 0"
              class="declineIcon"
              src="@/assets/images/decline.png"
              alt=""
            />
            <img
              v-show="changeRateEvent(originData[0].pv, originData[1].pv) > 0"
              class="riseImg"
              src="@/assets/images/rise.png"
              alt=""
            />
          </p>
          <p class="second">
            {{
              changeRateEvent(
                originData[0].visitCount,
                originData[1].visitCount
              )
            }}%
            <img
              v-show="
                changeRateEvent(
                  originData[0].visitCount,
                  originData[1].visitCount
                ) < 0
              "
              class="declineIcon"
              src="@/assets/images/decline.png"
              alt=""
            />
            <img
              v-show="
                changeRateEvent(
                  originData[0].visitCount,
                  originData[1].visitCount
                ) > 0
              "
              class="riseImg"
              src="@/assets/images/rise.png"
              alt=""
            />
          </p>
          <p class="second">
            {{ changeRateEvent(originData[0].uv, originData[1].uv) }}%
            <img
              v-show="changeRateEvent(originData[0].uv, originData[1].uv) < 0"
              class="declineIcon"
              src="@/assets/images/decline.png"
              alt=""
            />
            <img
              v-show="changeRateEvent(originData[0].uv, originData[1].uv) > 0"
              class="riseImg"
              src="@/assets/images/rise.png"
              alt=""
            />
          </p>
          <p class="second">
            {{ changeRateEvent(originData[0].ipCount, originData[1].ipCount) }}%
            <img
              v-show="
                changeRateEvent(originData[0].ipCount, originData[1].ipCount) <
                0
              "
              class="declineIcon"
              src="@/assets/images/decline.png"
              alt=""
            />
            <img
              v-show="
                changeRateEvent(originData[0].ipCount, originData[1].ipCount) >
                0
              "
              class="riseImg"
              src="@/assets/images/rise.png"
              alt=""
            />
          </p>
          <p class="second">
            {{ changeRateEvent(originData[0].avgPv, originData[1].avgPv) }}%
            <img
              v-show="
                changeRateEvent(originData[0].avgPv, originData[1].avgPv) < 0
              "
              class="declineIcon"
              src="@/assets/images/decline.png"
              alt=""
            />
            <img
              v-show="
                changeRateEvent(originData[0].avgPv, originData[1].avgPv) > 0
              "
              class="riseImg"
              src="@/assets/images/rise.png"
              alt=""
            />
          </p>
          <p class="second">
            {{
              changeRateEvent(
                originData[0].avgVisitTime,
                originData[1].avgVisitTime
              )
            }}%
            <img
              v-show="
                changeRateEvent(
                  originData[0].avgVisitTime,
                  originData[1].avgVisitTime
                ) < 0
              "
              class="declineIcon"
              src="@/assets/images/decline.png"
              alt=""
            />
            <img
              v-show="
                changeRateEvent(
                  originData[0].avgVisitTime,
                  originData[1].avgVisitTime
                ) > 0
              "
              class="riseImg"
              src="@/assets/images/rise.png"
              alt=""
            />
          </p>
          <p class="second">
            {{
              changeRateEvent(
                originData[0].bounceRate,
                originData[1].bounceRate,
                true
              )
            }}%
            <img
              v-show="
                changeRateEvent(
                  originData[0].bounceRate,
                  originData[1].bounceRate
                ) < 0
              "
              class="declineIcon"
              src="@/assets/images/decline.png"
              alt=""
            />
            <img
              v-show="
                changeRateEvent(
                  originData[0].bounceRate,
                  originData[1].bounceRate
                ) > 0
              "
              class="riseImg"
              src="@/assets/images/rise.png"
              alt=""
            />
          </p>
        </div>
      </div>
    </div>
    <div class="bid-list-page" v-if="byVisitedPage">
      <div class="bid-list-header">
        <div class="header-name w156">
          浏览量
          <div class="parentPosition">
          <el-popover
            placement="bottom-start"
            width="200"
            trigger="hover"
            class="popImg"
          >
        
          <div v-html="$sharedText.pv" style="padding: 5px; font-size: 12px">
            </div>
            <img
              slot="reference"
              class="icon-question"
              src="@/assets/images/question.png"
              alt=""
            />
          </el-popover>
          </div>
        </div>
        <div class="header-name w156">
          访客数
          <div class="parentPosition">
          <el-popover
            placement="bottom-start"
            width="200"
            trigger="hover"
            class="popImg"
          >
          <div v-html="$sharedText.uv" style="padding: 5px; font-size: 12px">
            </div>
            <img
              slot="reference"
              class="icon-question"
              src="@/assets/images/question.png"
              alt=""
            />
          </el-popover>
          </div>
        </div>
        <div class="header-name w156">
            贡献下游浏览量
            <div class="parentPosition">
            <el-popover
            placement="bottom-start"
            width="200"
            trigger="hover"
            class="popImg"
          >
            <div v-html="$sharedText.downPvCount" style="padding: 5px; font-size: 12px">
            </div>
            <img
              slot="reference"
              class="icon-question"
              src="@/assets/images/question.png"
              alt=""
            />
          </el-popover>
          </div>
        </div>
        <div class="header-name w156">
            退出页次数
            <div class="parentPosition">
            <el-popover
            placement="bottom-start"
            width="200"
            trigger="hover"
            class="popImg"
          >
          <div v-html="$sharedText.exitCount" style="padding: 5px; font-size: 12px">
          </div>
            <img
              slot="reference"
              class="icon-question"
              src="@/assets/images/question.png"
              alt=""
            />
          </el-popover>
          </div>
        </div>
          <!-- 更新平均时长算法 -->
        <div v-if="isUpdateDuration" class="header-name w156">
          页面平均浏览时长
          <div class="parentPosition">
            <el-popover
              placement="bottom-start"
              width="200"
              trigger="hover"
              class="popImg"
            >
              <div
                v-html="$sharedText.avgPageBrowseTime"
                style="padding: 5px; font-size: 12px"
              ></div>
              <img
                slot="reference"
                class="icon-question"
                src="@/assets/images/question.png"
                alt=""
              />
            </el-popover>
          </div>
        </div>
        <!-- 默认平均时长算法 -->
        <div v-else class="header-name w156">
            平均访问时长
            <div class="parentPosition">
            <el-popover
            placement="bottom-start"
            width="200"
            trigger="hover"
            class="popImg"
          >
          <div v-html="$sharedText.avgVisitTime" style="padding: 5px; font-size: 12px">
          </div>
            <img
              slot="reference"
              class="icon-question"
              src="@/assets/images/question.png"
              alt=""
            />
          </el-popover>
          </div>
        </div>
        <div class="header-name w156">
          跳出率
          <div class="parentPosition">
          <el-popover
            placement="bottom-start"
            width="200"
            trigger="hover"
            class="popImg"
          >
            <div v-html="$sharedText.bounceRate" style="padding: 5px; font-size: 12px">
            </div>
            <img
              slot="reference"
              class="icon-question"
              src="@/assets/images/question.png"
              alt=""
            />
          </el-popover>
          </div>
        </div>
      </div>

      <div
        class="bid-list-record"
        style="display: flex; flex-direction: column"
      >
        <div
          class="bid-list-item w158"
          v-for="(item, index) in originData"
          :key="index"
        >
          <p :class="{ first: index == 0, second: index != 0 }">
            {{ item.pv || "--" }}
          </p>
          <p :class="{ first: index == 0, second: index != 0 }">
            {{ item.uv || "--" }}
          </p>
          <p :class="{ first: index == 0, second: index != 0 }">
            {{ item.downPvCount || "--" }}
          </p>
          <p :class="{ first: index == 0, second: index != 0 }">
            {{ item.exitCount || "--" }}
          </p>
          <p :class="{ first: index == 0, second: index != 0 }">
            {{ item.avgVisitTime | formatTime }}
          </p>
          <p :class="{ first: index == 0, second: index != 0 }">
            {{ item.bounceRate | percentage  }}
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { percentage, averageRules } from "@/utils/percent";
import { formatTime } from "@/utils/format";
export default {
  name: "originName",
  props: {
    byVisitedPage: {
      type: Boolean,
      default: false,
    },
    byAreaAnaly: {
      type: Boolean,
      default: false,
    },
    // 是否更新平均访问时长-计算方式不同
    isUpdateDuration: {
      type: Boolean,
      default: false,
    },
  },
  data() {
    return {
      originData: [],
      dateFlag: null,
    };
  },
  methods: {
    changeRateEvent(x, y, bounceRate) {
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
    formatTimeFun(val) {
      val = Math.floor(val);
      return formatTime(val);
    },
    originEvent(val, flag) {
      this.dateFlag = flag;
      this.originData = [];
      if (val instanceof Array) {
        let dateTime = val[0].dateTime.split("~");
        let dateTime2 = val[1].dateTime.split("~");
        let a = new Date(dateTime[0]).getTime();
        let b = new Date(dateTime2[0]).getTime();
        if (a >= b) {
          this.originData = val.reverse();
        } else {
          this.originData = val;
        }
      } else {
        this.originData.push(val);
      }
    },
    percentageFun(val) {
      return percentage(val);
    },
  },
};
</script>

<style lang="scss" scoped>
.declineIcon {
  width: 9px;
  height: 11.24px;
  margin-left: 7px;
}
.riseImg {
  width: 9px;
  height: 11.24px;
  margin-left: 7px;
}
.second {
  color: #4d4d4d;
  font-size: 13px;
}
.first {
  color: #2c7be5;
}
::v-deep.setFontTop {
  margin-top: 5px;
}
.parentPosition {
  position: relative;
  .popImg {
    position: absolute;
    left: 0;
    transform: translate(0, -50%); //左右上下
  }
}

.bid-list-header {
  padding-bottom: 10px;
  padding-top: 15px;
  display: flex;
  .header-name {
    width: 14%;
    justify-content: center;
    height: 30px;
    display: flex;
    align-items: center;
  }

  .w156 {
    font-size: 15px;
    font-weight: 400;
    line-height: 16px;
    color: #4d4d4d;
  }
  img {
    width: 11.44px;
    height: 11.44px;
    margin-left: 12px;
    cursor: pointer;
  }
}
.bid-list-record {
  display: flex;
  .bid-list-item {
    // width: 14%;
    width: 100%;
    // justify-content: center;
    height: 30px;
    display: flex;
    align-items: center;
    p {
      width: 14%;
      justify-content: center;
      height: 30px;
      display: flex;
      align-items: center;
    }
  }
  .w157 {
    font-size: 12px;
    font-weight: 400;
    line-height: 14px;
    color: #4d4d4d;
  }
  .w158 {
    font-size: 16px;
    font-weight: bold;
    color: #2c7be5;
    line-height: 17px;
  }
}
</style>
