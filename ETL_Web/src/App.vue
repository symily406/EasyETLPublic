<template>
  <div id="app">

    <router-view />
  </div>
</template>

<style lang="scss">
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
  height: 100%;
}



@keyframes tip-blink {

  0%,
  100% {
    box-shadow: 0 2px 12px rgba(255, 180, 0, 0.35);
  }

  50% {
    box-shadow: 0 2px 18px rgba(255, 140, 0, 0.65);
  }
}
</style>
