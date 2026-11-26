package com.bixww.sl.service;

import com.bixww.sl.model.StZqrlB;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * (StZqrlB)表服务接口
 *
 * @author makejava
 * @since 2022-12-28 11:31:18
 */
public interface StZqrlBService {

    Double getQByZ(String stcd, Double z);

    Double getZByQ(String stcd, Double q);

    List<StZqrlB> list(String stcd);
    void saveBatch(List<StZqrlB> list, int startRowNum);
    /**
     * 导入
     */
    Map<String, Object> importData(MultipartFile file);

    /**
     * Excel 导入。
     * @param file Excel 文件
     * @param stcd 指定测站编码；非空时覆盖 Excel 中的测站编码列（导入绑定所选站点，
     *             避免模板站码与所选站不一致导致数据落在其它站）
     */
    Map<String, Object> importData(MultipartFile file, String stcd);

    /**
     * 导出
     */
    void exportData(HttpServletResponse response, String stcd);

    /**
     * 新增/修改单条点据。编辑时传入原键（oldLnnm/oldBgtm/oldPtno），缺省回退到新值，
     * 即按新键做 upsert；新键已存在则抛 IllegalArgumentException。
     */
    void save(StZqrlB point, String oldLnnm, Date oldBgtm, java.math.BigDecimal oldPtno);

    /**
     * 按复合键删除单条点据
     */
    void delete(String stcd, String lnnm, Date bgtm, java.math.BigDecimal ptno);

    /**
     * 删除站点全部曲线点据（删站级联），返回删除点数
     */
    int deleteByStcd(String stcd);

    /**
     * 以曲线表为主的站点列表（只列已有曲线数据的站点，关联测站表补名称），含曲线数/点数统计
     */
    List<Map<String, Object>> stations();

    /**
     * 删除整条曲线（stcd+lnnm+bgtm），返回删除点数；不存在抛 IllegalArgumentException
     */
    int deleteCurve(String stcd, String lnnm, Date bgtm);
}

