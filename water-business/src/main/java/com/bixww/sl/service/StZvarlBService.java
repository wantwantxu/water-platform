package com.bixww.sl.service;

import com.bixww.sl.model.StZvarlB;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * (StZvarlB)表服务接口
 *
 * @author makejava
 * @since 2022-12-28 14:26:32
 */
public interface StZvarlBService {

    List<StZvarlB> list(String stcd);

    BigDecimal getW(String stcd, BigDecimal rz);

    /**
     * 新增/修改单条点据。编辑时传入原键（oldMstm/oldPtno），缺省回退到新值，即按新键 upsert。
     */
    void save(StZvarlB point, Date oldMstm, BigDecimal oldPtno);

    /**
     * 按复合键删除单条点据
     */
    void delete(String stcd, Date mstm, BigDecimal ptno);

    /**
     * 删除站点全部曲线点据（删站级联），返回删除点数
     */
    int deleteByStcd(String stcd);

    /**
     * 以曲线表为主的站点列表（只列已有曲线数据的站点，关联测站表补名称），含曲线数/点数统计
     */
    List<Map<String, Object>> stations();

    /**
     * 删除整条曲线（stcd+mstm），返回删除点数；不存在抛 IllegalArgumentException
     */
    int deleteCurve(String stcd, Date mstm);

    /**
     * Excel 导入
     */
    Map<String, Object> importData(MultipartFile file);

    /**
     * Excel 导入。
     * @param file Excel 文件
     * @param stcd 指定测站编码；非空时覆盖 Excel 中的测站编码列（导入绑定所选站点）
     */
    Map<String, Object> importData(MultipartFile file, String stcd);

    /**
     * Excel 导出
     */
    void exportData(HttpServletResponse response, String stcd);
}

