<template>
    <div>
      <router-view></router-view>
    </div>
  </template>
  
  <script>
  export default {
    components: {
      
    },
    computed: {},
    mounted() {
      this.$bus.$off("$createMethod");
      // 参数1 ： 下标 ; 参数2 ： 模型； 参数3：ture为切换，false为新建；
      this.$bus.$on("$createMethod", (val, formula, isChecked) => {
        this.$router.push({
          path: "creator",
          query: {
            createIndex: val,
            id: formula.id,
            from: "list",
          },
        });
      });
    },
    data() {
      return {};
    },
    methods: {},
  };
  </script>
  
  <style></style>
  