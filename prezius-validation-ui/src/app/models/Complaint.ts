import { ExamStatus } from '../enums/ExamStatus';

export interface Complaint {
  complaintId: string;
  orderBusinessId: string;
  positionId: string;
  positionNumber: number;
  formalExamStatus: ExamStatus;
  materialExamStatus: ExamStatus;
  validationStatus: ExamStatus;
  immediateCompliance: boolean;
  positionBatchCount: number;
  positionPieceCount: number;
  contestedBatchCount: number;
  contestedPieceCount: number;
  description: string;
  documentCount: number;
  complaintControlFeeHours: number;
}
