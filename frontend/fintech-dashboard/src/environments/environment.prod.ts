export const environment = {
  production: true,
  apiUrl: 'http://localhost:8080/api',
  apiGatewayUrl: 'http://localhost:8080',
  wsUrl: 'ws://localhost:8080/ws',
  
  // Service endpoints
  endpoints: {
    auth: '/auth',
    applications: '/applications',
    transactions: '/transactions',
    accounts: '/accounts',
    notifications: '/notifications',
    users: '/users'
  },
  
  // Feature flags
  features: {
    enableNotifications: true,
    enableCharts: true,
    enableExport: true,
    enableDocumentUpload: true
  },
  
  // Upload settings
  upload: {
    maxFileSize: 10485760, // 10MB
    allowedTypes: ['image/jpeg', 'image/png', 'application/pdf'],
    s3Bucket: 'fintech-documents-prod'
  },
  
  // Pagination
  pagination: {
    defaultPageSize: 10,
    pageSizeOptions: [5, 10, 25, 50, 100]
  }
};
