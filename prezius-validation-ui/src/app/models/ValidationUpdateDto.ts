import { ExamStatus } from '../enums/ExamStatus';

export interface ValidationUpdateDto {
  status: ExamStatus;
  controlSampleCount: number;
  comments: string;
}
