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

package com.zcunsoft.clklog.ups.listener;

import com.zcunsoft.clklog.common.utils.StringUtils;
import com.zcunsoft.clklog.ups.listener.vo.JobRpcEventType;
import com.zcunsoft.clklog.ups.listener.vo.JobRpcEventVo;
import com.zcunsoft.clklog.ups.models.enums.JobFlagEnum;
import com.zcunsoft.clklog.ups.rpc.JobRpcService;
import com.zcunsoft.clklog.ups.services.IUserGroupPortraitService;
import com.zcunsoft.clklog.ups.services.IUserGroupService;
import com.zcunsoft.clklog.ups.services.IUserTagService;
import com.zcunsoft.clklog.ups.util.ValueTypeMapDBTypeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 异步处理
 * @create :  2025/01/20 18:10
 **/
@Component
@RequiredArgsConstructor
@Slf4j
public class EventLocalListener {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private JobRpcService jobRpcService;
    @Autowired
    private IUserGroupService userGroupService;
    @Autowired
    private IUserTagService userTagService;
    @Autowired
    private IUserGroupPortraitService groupPortraitService;

    @EventListener
    public void jobRpcEvent(JobRpcEventVo event) {
        if (event != null) {
            try {
                if(event.getType() == JobRpcEventType.Add){
                    boolean result = jobRpcService.addRpcJob(event.getJobId(), event.getJobName(), event.getJobQueue(), event.getJobCron());
                    if(result){
                        updateLocalJobFlag(event, JobFlagEnum.Scheduling.getValue());
                    }
                }else
                if(event.getType() == JobRpcEventType.Update){
                    jobRpcService.reScheduleRpcJob(event.getJobId(), event.getJobName(), event.getJobQueue(), event.getJobCron());
                }else
                if(event.getType() == JobRpcEventType.Delete){
                    boolean result = jobRpcService.deleteRpcJob(event.getJobId(), event.getJobName(), event.getJobQueue());
                    if(result){
                        updateLocalJobFlag(event, JobFlagEnum.StopSchedule.getValue());
                    }
                }
            } catch (Exception e) {
                logger.error("系统异步事件处理jobRpc异常", e);
            }
        }
    }

    private void updateLocalJobFlag(JobRpcEventVo event, Integer jboFlag) {
        if(StringUtils.startsWith(event.getJobId(), ValueTypeMapDBTypeUtil.USER_TAG)){
            String id = StringUtils.remove(event.getJobId(), ValueTypeMapDBTypeUtil.USER_TAG);
            userTagService.jobFlag(id, jboFlag);
        }else if(StringUtils.startsWith(event.getJobId(), ValueTypeMapDBTypeUtil.USER_GROUP)){
            String id = StringUtils.remove(event.getJobId(), ValueTypeMapDBTypeUtil.USER_GROUP);
            userGroupService.jobFlag(id, jboFlag);
        }else if(StringUtils.startsWith(event.getJobId(), ValueTypeMapDBTypeUtil.USER_PORTRAIT)){
            String id = StringUtils.remove(event.getJobId(), ValueTypeMapDBTypeUtil.USER_PORTRAIT);
            groupPortraitService.jobFlag(id, jboFlag);
        }
    }
}
