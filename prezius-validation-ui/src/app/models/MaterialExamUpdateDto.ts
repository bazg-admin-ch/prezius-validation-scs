import { ExamStatus } from '../enums/ExamStatus';

export interface MaterialExamUpdateDto {
  status: ExamStatus;
  screeningTestCount: number;
  destructiveAnalysisRequired: boolean;
  certificateRequiredByEmployee: boolean;
  comments: string;
}
