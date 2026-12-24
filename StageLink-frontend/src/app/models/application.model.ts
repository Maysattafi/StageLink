export interface ApplicationRequest {
  offerId: number;
  coverLetter: string;
}

export interface ApplicationResponse {
  id: number;
  studentId: number;
  studentName: string;
  studentEmail: string;
  offerId: number;
  offerTitle: string;
  companyName: string;
  applicationDate: string;
  status: string;
  coverLetter: string;
}
