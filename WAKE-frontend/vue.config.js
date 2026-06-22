module.exports = {
  devServer: {
    allowedHosts: "all",
    headers: {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "GET, POST, PUT, PATCH, DELETE, OPTIONS",
      "Access-Control-Allow-Headers": "Origin, X-Requested-With, Content-Type, Accept, Authorization"
    },
    port: 3000,
    proxy: {
      "/api": {
        target: process.env.VUE_APP_API_PROXY || "http://localhost:8080",
        changeOrigin: true
      }
    }
  }
};
