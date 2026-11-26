import { ExamStatus } from '../enums/ExamStatus';
import { RiskProfile } from '../enums/RiskProfile';
import { CertificateCheckStatus } from '../enums/CertificateCheckStatus';
import { AnalysisOrderReference } from './AnalysisOrderReference';

export interface Validation {
  id: string;
  orderBusinessId: string;
  orderId: string;
  orderRiskProfile: RiskProfile;
  positionId: string;
  positionNumber: number;
  status: ExamStatus;
  controlSampleCount: number;
  comments: string;
  certificateCheckStatus: CertificateCheckStatus;
  analysisOrderReference: AnalysisOrderReference;
}
