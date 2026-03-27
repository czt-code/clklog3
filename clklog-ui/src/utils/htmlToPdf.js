// Copyright (c) [2023~2025] [ClkLog/上海至存网络科技有限公司]. All rights reserved.
// 
// This program is made available under the terms of the [ClkLog] License
// which accompanies this distribution, can be obtained from the root directory of this project.
//  
// 产品名称：ClkLog
// 产品型号：CDP企业版2.0
// 授权方：上海至存网络科技有限公司
// 受权方：福建省亿力信息技术有限公司
// 授权ID：CLKLOG-CDP2.0-C5675A2F
// 版本号：V2.2.2
// 发布时间：2025-12-30

import html2Canvas from "html2canvas";
import JsPDF from "jspdf";

export default {
  install(Vue, options) {
    Vue.prototype.$htmlToPdf = function (elementId, htmlTitle) {
      return new Promise((resolve, reject) => {
        var title = htmlTitle; // PDF title
        html2Canvas(document.getElementById(elementId), {
          allowTaint: true,
          taintTest: false,
          useCORS: true, // Ensure CORS settings are appropriate for cross-origin images
          dpi: window.devicePixelRatio * 5, // Increase dpi for better clarity
          scale: 5, // Increase scale to maintain image quality
        })
        .then(function (canvas) {
          const contentWidth = canvas.width;
          const contentHeight = canvas.height;
          const a4Width = 595.28; // A4 width in points
          const a4Height = 841.89; // A4 height in points
  
          // Calculate the scale to fit the content within A4 dimensions
          const scale = Math.min(a4Width / contentWidth, a4Height / contentHeight);
  
          // Calculate the dimensions of the scaled content
          const scaledWidth = contentWidth * scale;
          const scaledHeight = contentHeight * scale;
  
          // Center the image on the A4 page
          const offsetX = (a4Width - scaledWidth) / 2;
          const offsetY = 0;
  
          let pageData = canvas.toDataURL("image/jpeg", 1.0);
          let PDF = new JsPDF("", "pt", "a4");
  
          try {
            PDF.addImage(pageData, "JPEG", offsetX, offsetY, scaledWidth, scaledHeight);
            PDF.save(title + ".pdf");
  
            // If everything goes well, resolve the promise (return true)
            resolve(true);
          } catch (error) {
            // If an error occurs, reject the promise with false
            reject(false);
          }
        })
        .catch((error) => {
          // In case of any error during html2Canvas execution, reject the promise with false
          reject(false);
        });
      });
    };
  }
};