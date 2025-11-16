export interface BaseApplication {
  id?: number;
  applicationNumber?: string;
  userId: number;
  
  // Personal Information
  firstName: string;
  lastName: string;
  middleName?: string;
  dateOfBirth: Date;
  ssn: string;
  email: string;
  phoneNumber: string;
  
  // Address
  streetAddress: string;
  city: string;
  state: string;
  zipCode: string;
  country: string;
  residenceType: string;
  yearsAtAddress: number;
  monthsAtAddress: number;
  
  // Financial Information
  employmentStatus: string;
  employer?: string;
  occupation?: string;
  yearsEmployed?: number;
  monthsEmployed?: number;
  annualIncome: number;
  
  // Application Status
  status: ApplicationStatus;
  reviewedBy?: number;
  reviewedAt?: Date;
  reviewNotes?: string;
  
  // Timestamps
  createdAt?: Date;
  updatedAt?: Date;
}

export enum ApplicationStatus {
  PENDING = 'PENDING',
  UNDER_REVIEW = 'UNDER_REVIEW',
  ADDITIONAL_INFO_REQUIRED = 'ADDITIONAL_INFO_REQUIRED',
  APPROVED = 'APPROVED',
  REJECTED = 'REJECTED',
  WITHDRAWN = 'WITHDRAWN',
  COMPLETED = 'COMPLETED'
}

// Account Opening Application
export interface AccountApplication extends BaseApplication {
  accountType: string;
  initialDeposit: number;
  purposeOfAccount: string;
  isJointAccount: boolean;
  jointApplicantFirstName?: string;
  jointApplicantLastName?: string;
  jointApplicantSSN?: string;
  jointApplicantDateOfBirth?: Date;
  additionalServices: string[];
  preferredBranch?: string;
  referralCode?: string;
}

export interface AccountApplicationRequest {
  // Personal Information
  firstName: string;
  lastName: string;
  middleName?: string;
  dateOfBirth: string;
  ssn: string;
  email: string;
  phoneNumber: string;
  
  // Address
  streetAddress: string;
  city: string;
  state: string;
  zipCode: string;
  country: string;
  residenceType: string;
  yearsAtAddress: number;
  monthsAtAddress: number;
  
  // Financial Information
  employmentStatus: string;
  employer?: string;
  occupation?: string;
  yearsEmployed?: number;
  monthsEmployed?: number;
  annualIncome: number;
  
  // Account Specific
  accountType: string;
  initialDeposit: number;
  purposeOfAccount: string;
  isJointAccount: boolean;
  jointApplicantFirstName?: string;
  jointApplicantLastName?: string;
  jointApplicantSSN?: string;
  jointApplicantDateOfBirth?: string;
  additionalServices: string[];
  preferredBranch?: string;
  referralCode?: string;
}

// Vehicle Loan Application
export interface VehicleLoanApplication extends BaseApplication {
  vehicleType: string;
  vehicleYear: number;
  vehicleMake: string;
  vehicleModel: string;
  vehicleVIN?: string;
  vehicleCondition: string;
  vehiclePrice: number;
  downPayment: number;
  loanAmount: number;
  termMonths: number;
  requestedInterestRate?: number;
  
  hasTradeIn: boolean;
  tradeInYear?: number;
  tradeInMake?: string;
  tradeInModel?: string;
  tradeInVIN?: string;
  tradeInValue?: number;
  tradeInPayoffAmount?: number;
  
  hasCoApplicant: boolean;
  coApplicantFirstName?: string;
  coApplicantLastName?: string;
  coApplicantSSN?: string;
  coApplicantDateOfBirth?: Date;
  coApplicantAnnualIncome?: number;
}

export interface VehicleLoanApplicationRequest {
  // Personal Information (same as AccountApplicationRequest)
  firstName: string;
  lastName: string;
  middleName?: string;
  dateOfBirth: string;
  ssn: string;
  email: string;
  phoneNumber: string;
  streetAddress: string;
  city: string;
  state: string;
  zipCode: string;
  country: string;
  residenceType: string;
  yearsAtAddress: number;
  monthsAtAddress: number;
  employmentStatus: string;
  employer?: string;
  occupation?: string;
  yearsEmployed?: number;
  monthsEmployed?: number;
  annualIncome: number;
  
  // Vehicle Information
  vehicleType: string;
  vehicleYear: number;
  vehicleMake: string;
  vehicleModel: string;
  vehicleVIN?: string;
  vehicleCondition: string;
  vehiclePrice: number;
  downPayment: number;
  loanAmount: number;
  termMonths: number;
  
  // Trade-In
  hasTradeIn: boolean;
  tradeInYear?: number;
  tradeInMake?: string;
  tradeInModel?: string;
  tradeInVIN?: string;
  tradeInValue?: number;
  tradeInPayoffAmount?: number;
  
  // Co-Applicant
  hasCoApplicant: boolean;
  coApplicantFirstName?: string;
  coApplicantLastName?: string;
  coApplicantSSN?: string;
  coApplicantDateOfBirth?: string;
  coApplicantAnnualIncome?: number;
}

// Personal Loan Application
export interface PersonalLoanApplication extends BaseApplication {
  loanPurpose: string;
  loanAmount: number;
  termMonths: number;
  requestedInterestRate?: number;
  
  hasCollateral: boolean;
  collateralType?: string;
  collateralValue?: number;
  collateralDescription?: string;
  
  monthlyHousingPayment: number;
  otherMonthlyDebtPayments: number;
  debtToIncomeRatio?: number;
  
  hasBankruptcy: boolean;
  bankruptcyYear?: number;
  hasForeclosure: boolean;
  foreclosureYear?: number;
}

// Home Equity Application
export interface HomeEquityApplication extends BaseApplication {
  loanPurpose: string;
  requestedAmount: number;
  termMonths: number;
  
  propertyAddress: string;
  propertyCity: string;
  propertyState: string;
  propertyZipCode: string;
  propertyType: string;
  propertyValue: number;
  yearPurchased: number;
  purchasePrice: number;
  
  firstMortgageBalance: number;
  firstMortgagePayment: number;
  firstMortgageLender: string;
  hasSecondMortgage: boolean;
  secondMortgageBalance?: number;
  secondMortgagePayment?: number;
  
  estimatedEquity?: number;
  loanToValueRatio?: number;
}

// Credit Card Application
export interface CreditCardApplication extends BaseApplication {
  cardType: string;
  requestedCreditLimit: number;
  
  hasBalanceTransfer: boolean;
  balanceTransferAmount?: number;
  currentCardIssuer?: string;
  
  monthlyHousingPayment: number;
  otherCreditCardDebt: number;
  totalMonthlyDebtPayments: number;
  
  creditScore?: number;
  
  preferredRewardProgram?: string;
  additionalCardholders?: string[];
}

// Application Response
export interface ApplicationResponse {
  id: number;
  applicationNumber: string;
  applicationType: string;
  status: ApplicationStatus;
  createdAt: Date;
  updatedAt: Date;
  reviewedBy?: number;
  reviewedAt?: Date;
  reviewNotes?: string;
  applicationData: any;
}

// Application List Item
export interface ApplicationListItem {
  id: number;
  applicationNumber: string;
  applicationType: string;
  applicantName: string;
  status: ApplicationStatus;
  requestedAmount?: number;
  createdAt: Date;
}
