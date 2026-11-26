import { ExamStatus } from '../enums/ExamStatus';

export interface MaterialExam {
  id: string;
  orderBusinessId: string;
  orderId: string;
  positionId: string;
  positionNumber: number;
  status: ExamStatus;
  screeningTestCount: number;
  destructiveAnalysisRequired: boolean;
  recommendedScreeningTestCount: number;
  recommendedAnalysisCount: number;
  certificateRequiredBySystem: boolean;
  certificateRequiredByEmployee: boolean;
  comments: string;
  hasReferencedAnalysisOrder: boolean;
}
