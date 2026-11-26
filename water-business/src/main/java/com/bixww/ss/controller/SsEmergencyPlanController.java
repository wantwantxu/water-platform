package com.bixww.ss.controller;
import com.bixww.ss.model.SsEmergencyPlan;
import com.bixww.ss.query.SsEmergencyPlanQuery;
import com.bixww.ss.service.impl.SsEmergencyPlanServiceImpl;
import com.bixww.xcommon.vo.CommonResult;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@RestController
@RequestMapping(value = "/emergencyplan")
public class SsEmergencyPlanController {

    @Autowired
    private SsEmergencyPlanServiceImpl service;


   private String path="/home/files/";

    /**
     * 应急预案接口
     * @return
     */
    @RequestMapping(value = "/list")
    @ResponseBody
    public CommonResult<List<SsEmergencyPlan>> listNew(SsEmergencyPlanQuery query) {
        List<SsEmergencyPlan> list = service.list(query);
        return CommonResult.success(list);
    }

    /**
     * 添加
     * @param
     * @return
     */
    @RequestMapping(value = "/insert")
    @ResponseBody
    public CommonResult<Integer> insert(@RequestBody SsEmergencyPlan emergencyPlan){
        Integer integer = service.insertEmergencyPlan(emergencyPlan);
        return CommonResult.success(integer);

    }

    /**
     * 修改
     * @param
     * @return
     */

    @RequestMapping(value = "/updateById")
    @ResponseBody
    public CommonResult<Integer> update(@RequestBody SsEmergencyPlan emergencyPlan){
        Integer integer = service.updateEmergencyPlan(emergencyPlan);
        return CommonResult.success(integer);

    }


    /**
     * 单个删除
     * @param query
     * @return
     */
    @RequestMapping(value = "/delete",method = RequestMethod.POST)
    @ResponseBody
    private CommonResult<Integer> delete(@RequestBody SsEmergencyPlanQuery query){
        int count = service.deleteById(query);
        return CommonResult.success(count);
    }

    /**
     * 批量删除
     * @param idList
     * @return
     */
    @RequestMapping(value = "/deleteMultiple")
    @ResponseBody
    public CommonResult<Integer> delete(@RequestBody List<Integer> idList){
        Integer integer = service.deletes(idList);
        return CommonResult.success(integer);

    }


    /**
     * 附件上传
     * @param file
     * @return
     */
    @RequestMapping(value = "/upload",method = RequestMethod.POST)
    @ApiOperation(value = "附件上传")
    @ResponseBody
    public CommonResult<Map<String, Object>> importData(@RequestPart("file") MultipartFile file) {
        if (!file.isEmpty()) {
            try {
                SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmssSSS");
                String fileName="emergencyPlan/"+formatter.format(new Date())+".pdf";
                InputStream inputStream=file.getInputStream();
                File tmp = new File(path+fileName);
                OutputStream os = new FileOutputStream(tmp);
                int bytesRead = 0;
                byte[] buffer = new byte[500];
                while ((bytesRead = inputStream.read(buffer, 0, 500)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
                inputStream.close();
                os.close();
                Map<String, Object> importData =new HashMap<>();
                importData.put("emergencyPlanUrl",fileName);
                return CommonResult.success(importData);
            } catch (IOException e) {
                e.printStackTrace();
                return CommonResult.failed("文件保存失败");
            }
        } else {
            return CommonResult.failed("文件为空");
        }
    }


    /**
     * @param
     * @param response
     * @功能描述 下载文件:
     */
    @RequestMapping(value ="/download",method = RequestMethod.POST)
    public void download(SsEmergencyPlanQuery query, HttpServletResponse response) {
        try {
            SsEmergencyPlan ssEmergencyPlan= service.list(query).get(0);
            String fileUrl = ssEmergencyPlan.getEmergencyPlanUrl();
            // file是指想要下载的文件
            File file = new File(path+fileUrl);
            // 获取文件名
            String filename = file.getName();
            // 将文件写入输入流
            FileInputStream fileInputStream = new FileInputStream(file);
            InputStream fis = new BufferedInputStream(fileInputStream);
            byte[] buffer = new byte[fis.available()];
            fis.read(buffer);
            fis.close();

            //清空response
            response.reset();
            //设置response的Header
            response.setContentType("application/pdf");
            response.setCharacterEncoding("UTF-8");
            response.addHeader("Access-Control-Allow-Origin", "*");//解决跨域
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            response.addHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(filename, "UTF-8"));
            response.addHeader("Content-Length", "" + file.length());
            OutputStream outputStream = new BufferedOutputStream(response.getOutputStream());
            response.setContentType("application/octet-stream");
            outputStream.write(buffer);
            outputStream.flush();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * 在线预览pdf
     * @param query
     * @return
     */
    @RequestMapping(value = "/showPdf")
    public CommonResult<String> showPdf(SsEmergencyPlanQuery query) {
        try {
            SsEmergencyPlan ssEmergencyPlan= service.list(query).get(0);
            String fileUrl = ssEmergencyPlan.getEmergencyPlanUrl();
            // pdfFile是指想要下载的文件
            File pdfFile = new File(path+fileUrl);

            // 指定要读取的PDF文件路径
            if(!pdfFile.exists()){
                return CommonResult.failed("没有找到文件！");
            }
            // 读取PDF文件内容
            FileInputStream fileInputStream = new FileInputStream(pdfFile);
            byte[] pdfData = new byte[(int) pdfFile.length()];
            fileInputStream.read(pdfData);
            fileInputStream.close();
            // 将PDF内容编码为Base64
            String base64PDF = Base64.getEncoder().encodeToString(pdfData);
            return CommonResult.success(base64PDF);
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed();
        }
    }

}
