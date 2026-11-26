import { ExamStatus } from '../enums/ExamStatus';

export interface FormalExam {
  id: string;
  orderBusinessId: string;
  orderId: string;
  positionId: string;
  positionNumber: number;
  status: ExamStatus;
  examCount: number;
  responsibilityMark: string;
  comments: string;
  positionPieceCount: number;
}
