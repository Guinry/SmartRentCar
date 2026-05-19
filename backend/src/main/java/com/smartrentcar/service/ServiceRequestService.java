package com.smartrentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartrentcar.domain.constant.Statuses;
import com.smartrentcar.domain.entity.Merchant;
import com.smartrentcar.domain.entity.ServiceRequest;
import com.smartrentcar.dto.service.ServiceRequestCreateRequest;
import com.smartrentcar.dto.service.ServiceRequestStatusRequest;
import com.smartrentcar.mapper.ServiceRequestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceRequestService {
    private final ServiceRequestMapper serviceRequestMapper;
    private final MerchantService merchantService;

    public ServiceRequest create(Long userId, ServiceRequestCreateRequest request) {
        ServiceRequest serviceRequest = new ServiceRequest();
        serviceRequest.setUserId(userId);
        serviceRequest.setServiceType(request.getServiceType());
        serviceRequest.setName(request.getName());
        serviceRequest.setPhone(request.getPhone());
        serviceRequest.setCity(request.getCity());
        serviceRequest.setStartTime(request.getStartTime());
        serviceRequest.setEndTime(request.getEndTime());
        serviceRequest.setPassengers(request.getPassengers());
        serviceRequest.setBudget(request.getBudget());
        serviceRequest.setCompanyName(request.getCompanyName());
        serviceRequest.setRouteFrom(request.getRouteFrom());
        serviceRequest.setRouteTo(request.getRouteTo());
        serviceRequest.setRequirements(request.getRequirements());
        serviceRequest.setStatus(Statuses.OPEN);
        serviceRequestMapper.insert(serviceRequest);
        return serviceRequest;
    }

    public List<ServiceRequest> myRequests(Long userId) {
        return Sorts.desc(serviceRequestMapper.selectList(new LambdaQueryWrapper<ServiceRequest>().eq(ServiceRequest::getUserId, userId)), ServiceRequest::getId);
    }

    public List<ServiceRequest> merchantRequests(Long userId) {
        Merchant merchant = merchantService.merchantByUserId(userId);
        return Sorts.desc(serviceRequestMapper.selectList(new LambdaQueryWrapper<ServiceRequest>()
                .and(wrapper -> wrapper.eq(ServiceRequest::getMerchantId, merchant.getId()).or().isNull(ServiceRequest::getMerchantId))), ServiceRequest::getId);
    }

    public List<ServiceRequest> allRequests() {
        return Sorts.desc(serviceRequestMapper.selectList(null), ServiceRequest::getId);
    }

    public ServiceRequest updateStatus(Long id, ServiceRequestStatusRequest request) {
        ServiceRequest serviceRequest = serviceRequestMapper.selectById(id);
        if (serviceRequest == null) {
            return null;
        }
        serviceRequest.setStatus(request.getStatus());
        serviceRequest.setRemark(request.getRemark());
        serviceRequestMapper.updateById(serviceRequest);
        return serviceRequest;
    }
}
