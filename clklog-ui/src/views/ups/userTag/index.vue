<template>
  <div>
    <router-view></router-view>
  </div>
</template>

<script>
import newbuiltTag from "./tag-creator.vue";
import tagList from "./tag-list.vue";
export default {
  components: {
    newbuiltTag,
    tagList,
  },
  computed: {
    projectName() {
      return this.$store.getters.projectName;
    },
  },
  mounted() {
    this.$bus.$off("$createMethod");
    // 参数1 ： 下标 ; 参数2 ： 模型； 参数3：ture为切换，false为新建；
    this.$bus.$on("$createMethod", (val, formula, fromPage) => {
      let query = {
        createIndex: val,
        // 3.切换项目 / 项目和标签模型不匹配则跳到list page;通过项目名来进行匹配
        projectName: this.projectName,
      };
      if (formula.id) {
        query.id = formula.id;
      }
      if (fromPage) {
        query.createType = "custom";
      }
      this.$router.push({
        path: "create",
        query: query,
      });
    });
  },
  data() {
    return {
      isTagList: true,
      createIndex: "1",
      formula: "",
    };
  },
  methods: {
    openDialogRules(val) {
      this.isTagList = val;
    },
  },
};
</script>

<style></style>
