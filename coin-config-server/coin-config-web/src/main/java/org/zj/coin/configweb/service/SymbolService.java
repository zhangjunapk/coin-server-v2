package org.zj.coin.configweb.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zj.coin.config.common.po.Symbol;
import org.zj.coin.configweb.dao.SymbolMapper;

/**
 * @author ZhangJun
 */
@Service
public class SymbolService {

  @Autowired
  private SymbolMapper symbolMapper;

 public List<Symbol> getSymbolList() {
    return symbolMapper.selectList(Wrappers.lambdaQuery());
  }
}
