import { ExamStatus } from '../enums/ExamStatus';

export interface FormalExamUpdateDto {
  status: ExamStatus;
  examCount: number;
  comments: string;
}
