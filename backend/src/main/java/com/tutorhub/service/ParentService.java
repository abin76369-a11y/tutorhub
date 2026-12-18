package com.tutorhub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tutorhub.common.PageResult;
import com.tutorhub.entity.ParentUser;
import com.tutorhub.mapper.ParentUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 家长用户服务（管理员查看/管理注册家长）
 */
@Service
@RequiredArgsConstructor
public class ParentService {

    private final ParentUserMapper parentUserMapper;

    /** 分页 + 关键字（手机号/昵称）搜索 */
    public PageResult<ParentUser> page(int page, int size, String keyword) {
        LambdaQueryWrapper<ParentUser> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(ParentUser::getUsername, keyword)
                    .or().like(ParentUser::getNickname, keyword));
        }
        qw.orderByDesc(ParentUser::getId);
        Page<ParentUser> p = parentUserMapper.selectPage(new Page<>(page, size), qw);
        return PageResult.of(p.getTotal(), p.getRecords());
    }

    public void delete(Long id) {
        parentUserMapper.deleteById(id);
    }
}
