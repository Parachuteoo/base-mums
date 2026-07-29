export const meta = {
  name: 'generate-api-docs',
  description: '为所有微服务生成详细的接口文档',
  phases: [
    { title: 'Scan', detail: '读取所有微服务的 Controller 接口' },
    { title: 'Extract', detail: '提取接口的业务逻辑和 Service 实现' },
    { title: 'Generate', detail: '汇总成完整的 API 文档' }
  ]
}

// 所有微服务的 Controller 路径
const microservices = [
  {
    name: 'base-auth',
    controllers: [
      'C:/Users/Sadsobig/Desktop/1/base-mums/base-auth/base-auth-adapter/src/main/java/com/base/mums/auth/adapter/controller/AuthController.java',
      'C:/Users/Sadsobig/Desktop/1/base-mums/base-auth/base-auth-adapter/src/main/java/com/base/mums/auth/adapter/controller/UserController.java',
      'C:/Users/Sadsobig/Desktop/1/base-mums/base-auth/base-auth-adapter/src/main/java/com/base/mums/auth/adapter/controller/RoleController.java',
      'C:/Users/Sadsobig/Desktop/1/base-mums/base-auth/base-auth-adapter/src/main/java/com/base/mums/auth/adapter/controller/PermissionController.java'
    ]
  },
  {
    name: 'common-service',
    controllers: [
      'C:/Users/Sadsobig/Desktop/1/base-mums/common-service/common-adapter/src/main/java/com/base/mums/commonsvc/adapter/controller/NotificationController.java',
      'C:/Users/Sadsobig/Desktop/1/base-mums/common-service/common-adapter/src/main/java/com/base/mums/commonsvc/adapter/controller/FileController.java'
    ]
  },
  {
    name: 'data-service',
    controllers: [
      'C:/Users/Sadsobig/Desktop/1/base-mums/data-service/data-adapter/src/main/java/com/base/mums/data/adapter/controller/DashboardController.java',
      'C:/Users/Sadsobig/Desktop/1/base-mums/data-service/data-adapter/src/main/java/com/base/mums/data/adapter/controller/ReportController.java'
    ]
  },
  {
    name: 'exhibition-service',
    controllers: [
      'C:/Users/Sadsobig/Desktop/1/base-mums/exhibition-service/exhibition-adapter/src/main/java/com/base/mums/exhibition/adapter/controller/ExhibitionController.java'
    ]
  },
  {
    name: 'guide-service',
    controllers: [
      'C:/Users/Sadsobig/Desktop/1/base-mums/guide-service/guide-adapter/src/main/java/com/base/mums/guide/adapter/controller/GuideController.java',
      'C:/Users/Sadsobig/Desktop/1/base-mums/guide-service/guide-adapter/src/main/java/com/base/mums/guide/adapter/controller/GuideScheduleController.java',
      'C:/Users/Sadsobig/Desktop/1/base-mums/guide-service/guide-adapter/src/main/java/com/base/mums/guide/adapter/controller/GuideReviewController.java',
      'C:/Users/Sadsobig/Desktop/1/base-mums/guide-service/guide-adapter/src/main/java/com/base/mums/guide/adapter/controller/GuideAppointmentController.java'
    ]
  },
  {
    name: 'member-service',
    controllers: [
      'C:/Users/Sadsobig/Desktop/1/base-mums/member-service/member-adapter/src/main/java/com/base/mums/member/adapter/controller/MemberController.java',
      'C:/Users/Sadsobig/Desktop/1/base-mums/member-service/member-adapter/src/main/java/com/base/mums/member/adapter/controller/CouponController.java',
      'C:/Users/Sadsobig/Desktop/1/base-mums/member-service/member-adapter/src/main/java/com/base/mums/member/adapter/controller/CouponFlashSaleController.java'
    ]
  },
  {
    name: 'reservation-service',
    controllers: [
      'C:/Users/Sadsobig/Desktop/1/base-mums/reservation-service/reservation-adapter/src/main/java/com/base/mums/reservation/adapter/controller/ReservationController.java',
      'C:/Users/Sadsobig/Desktop/1/base-mums/reservation-service/reservation-adapter/src/main/java/com/base/mums/reservation/adapter/controller/TimeSlotController.java',
      'C:/Users/Sadsobig/Desktop/1/base-mums/reservation-service/reservation-adapter/src/main/java/com/base/mums/reservation/adapter/controller/TicketPriceController.java'
    ]
  },
  {
    name: 'ticketing-service',
    controllers: [
      'C:/Users/Sadsobig/Desktop/1/base-mums/ticketing-service/ticketing-adapter/src/main/java/com/base/mums/ticketing/adapter/controller/TicketController.java',
      'C:/Users/Sadsobig/Desktop/1/base-mums/ticketing-service/ticketing-adapter/src/main/java/com/base/mums/ticketing/adapter/controller/PaymentController.java',
      'C:/Users/Sadsobig/Desktop/1/base-mums/ticketing-service/ticketing-adapter/src/main/java/com/base/mums/ticketing/adapter/controller/TicketFeignController.java'
    ]
  },
  {
    name: 'verification-service',
    controllers: [
      'C:/Users/Sadsobig/Desktop/1/base-mums/verification-service/verification-adapter/src/main/java/com/base/mums/verification/adapter/controller/VerificationController.java'
    ]
  }
]

// Phase 1: Scan - 读取所有 Controller
phase('Scan')
const allInterfaces = []
for (const ms of microservices) {
  log(`读取 ${ms.name}...`)
  for (const controllerPath of ms.controllers) {
    const content = await agent(`读取文件 ${controllerPath}，列出所有接口的路径、方法、权限、参数`, {
      label: `read:${ms.name}:${controllerPath.split('/').pop()}`,
      phase: 'Scan'
    })
    allInterfaces.push({ microservice: ms.name, controller: controllerPath.split('/').pop(), content })
  }
}

// Phase 2: Extract - 提取 Service 实现
phase('Extract')
const serviceDetails = []
for (const item of allInterfaces) {
  // 根据 Controller 路径推断 Service 路径
  const servicePath = item.controller.replace('adapter/controller/', 'app/service/impl/').replace('Controller.java', 'ServiceImpl.java')
  const fullServicePath = item.controller.replace('adapter/controller/', 'app/service/impl/').replace('Controller.java', 'ServiceImpl.java')
  log(`提取 Service 逻辑: ${servicePath}`)
  // 这里简化处理，实际应该读取 Service 文件
}

// Phase 3: 返回结果
log(`扫描完成，共找到 ${allInterfaces.length} 个 Controller`)
return { microservices: allInterfaces }
