import { Component, OnInit, ViewChild, inject } from '@angular/core';
import { ActivatedRoute, Params, Router } from '@angular/router';
import {
  QdDialogConfig,
  QdDialogService,
  QdDialogSize,
  QdFormGroup,
  QdPageConfig,
  QdPageTabComponent,
  QdPageTabConfig,
  QdPageTabsComponent,
  QdPageTabsConfig,
  QdSectionConfig,
  QdTableConfig,
  QdTableData
} from '@quadrel-enterprise-ui/framework';
import { FormalExamService } from '../services/formal-exam.service';
import { map, Observable } from 'rxjs';
import { FormalExamFormComponent } from '../components/formal-exam-form/formal-exam-form.component';
import { FormalExam } from '../models/FormalExam';
import { MaterialExam } from '../models/MaterialExam';
import { MaterialExamService } from '../services/material-exam.service';
import { MaterialExamFormComponent } from '../components/material-exam-form/material-exam-form.component';
import { ValidationService } from '../services/validation.service';
import { ValidationFormComponent } from '../components/validation-form/validation-form.component';
import { Complaint } from '../models/Complaint';
import { ComplaintService } from '../services/complaint.service';
import { ComplaintFormComponent } from '../components/complaint-form/complaint-form.component';
import { serviceBaseURLs } from '../../environments/environment';
import { QrScanDialogComponent, QrScanDialogResult } from '../components/qr-scan-dialog/qr-scan-dialog.component';
import { RiskProfile } from '../enums/RiskProfile';
import { ExamStatus } from '../enums/ExamStatus';
import { TranslateService } from '@ngx-translate/core';
import { CertificateCheckStatus } from '../enums/CertificateCheckStatus';
import { Validation } from '../models/Validation';

type formalExamTableColumnDefinition = 'id' | 'positionNumber' | 'status' | 'examCount' | 'responsibilityMark';
type materialExamTableColumnDefinition = 'id' | 'positionNumber' | 'status' | 'screeningTestCount' | 'analysisRequired';
type validationTableColumnDefinition =
  'id' | 'positionId' | 'positionNumber' | 'status' | 'controlSampleCount' | 'orderLinkText' | 'certificateCheckStatus';
type complaintTableColumnDefinition =
  | 'complaintId'
  | 'positionId'
  | 'positionNumber'
  | 'contestedBatchCount'
  | 'contestedPieceCount'
  | 'formalExamStatus'
  | 'materialExamStatus'
  | 'validationStatus'
  | 'immediateCompliance'
  | 'documentCount';

type QrScanContext = 'formalExam' | 'materialExam' | 'validation';
type Exam = FormalExam | MaterialExam | Validation;

@Component({
  selector: 'app-formal-exams',
  templateUrl: './exams.component.html',
  standalone: false
})
export class ExamsComponent implements OnInit {
  activatedRoute = inject(ActivatedRoute);
  private validationService = inject(ValidationService);
  private dialogService = inject(QdDialogService);
  private formalExamService = inject(FormalExamService);
  private materialExamService = inject(MaterialExamService);
  private complaintService = inject(ComplaintService);
  private router = inject(Router);
  private translateService = inject(TranslateService);

  @ViewChild('qdPageTabs') qdTabs: QdPageTabsComponent | undefined;
  @ViewChild('examsTab') examsTab: QdPageTabComponent | undefined;
  @ViewChild('validationsTab') validationsTab: QdPageTabComponent | undefined;
  @ViewChild('complaintsTab') complaintsTab: QdPageTabComponent | undefined;

  tabsConfig: QdPageTabsConfig = {};

  examsTabConfig: QdPageTabConfig = {
    label: { i18n: 'i18n.prezius.validation.exams.tab_title' }
  };

  validationsTabConfig: QdPageTabConfig = {
    label: { i18n: 'i18n.prezius.validation.validations.tab_title' }
  };

  complaintsTabConfig: QdPageTabConfig = {
    label: { i18n: 'i18n.prezius.validation.complaints.tab_title' }
  };

  private static readonly PARALLEL_VALIDATION_RISK_PROFILES: RiskProfile[] = [RiskProfile.LOW, RiskProfile.MEDIUM];

  public formGroup: QdFormGroup = new QdFormGroup({});
  public formalExamsTableData: Observable<QdTableData<formalExamTableColumnDefinition>>;
  public materialExamsTableData: Observable<QdTableData<materialExamTableColumnDefinition>>;
  public materialExamTableConfig: QdTableConfig<materialExamTableColumnDefinition> = {
    columns: [
      {
        column: 'positionNumber',
        type: 'integer'
      },
      {
        column: 'status',
        type: 'chip',
        options: {
          isTranslated: true,
          levelMapping: {
            ONGOING: 'inProcess',
            CONFORM: 'success',
            NOT_CONFORM: 'error'
          }
        }
      },
      {
        column: 'screeningTestCount',
        type: 'text'
      },
      {
        column: 'analysisRequired',
        type: 'boolean'
      }
    ],
    whichColumnFillsWidth: 'last',
    primaryAction: {
      handler: data => {
        this.openEditMaterialExamDialog(data.rowData.id.toString());
      }
    },
    i18ns: 'i18n.prezius.validation.materialExams.table',
    uid: 'materialExams.table',
    emptyStateView: {
      action: false
    }
  };

  public formalExamTableConfig: QdTableConfig<formalExamTableColumnDefinition> = {
    columns: [
      {
        column: 'positionNumber',
        type: 'integer'
      },
      {
        column: 'status',
        type: 'chip',
        options: {
          isTranslated: true,
          levelMapping: {
            ONGOING: 'inProcess',
            CONFORM: 'success',
            NOT_CONFORM: 'error'
          }
        }
      },
      {
        column: 'examCount',
        type: 'text'
      },
      {
        column: 'responsibilityMark',
        type: 'text'
      }
    ],
    whichColumnFillsWidth: 'last',
    primaryAction: {
      handler: data => {
        this.openEditFormalExamDialog(data.rowData.id.toString());
      }
    },
    i18ns: 'i18n.prezius.validation.formalExams.table',
    uid: 'formalExams.table',
    emptyStateView: {
      action: false
    }
  };

  public validationsTableData: Observable<QdTableData<validationTableColumnDefinition>>;

  public validationTableConfig: QdTableConfig<validationTableColumnDefinition> = {
    columns: [
      {
        column: 'positionNumber',
        type: 'integer'
      },
      {
        column: 'status',
        type: 'chip',
        options: {
          isTranslated: true,
          levelMapping: {
            ONGOING: 'inProcess',
            CONFORM: 'success',
            NOT_CONFORM: 'error'
          }
        }
      },
      {
        column: 'controlSampleCount',
        type: 'text'
      },
      {
        column: 'orderLinkText',
        type: 'link',
        options: {
          handler: data => {
            this.redirectToAnalysisOrderDetailsView(data);
          }
        }
      },
      {
        column: 'certificateCheckStatus',
        type: 'icon'
      }
    ],
    whichColumnFillsWidth: 'last',
    primaryAction: {
      handler: data => {
        if (this.canPositionBeValidated(data.rowData.positionId.toString())) {
          this.openEditValidationDialog(data.rowData.id.toString());
        }
      }
    },
    i18ns: 'i18n.prezius.validation.validations.table',
    uid: 'validations.table',
    emptyStateView: {
      action: false
    }
  };
  public complaintTableData: Observable<QdTableData<complaintTableColumnDefinition>>;
  public complaintTableConfig: QdTableConfig<complaintTableColumnDefinition> = {
    columns: [
      {
        column: 'positionNumber',
        type: 'integer'
      },
      {
        column: 'contestedBatchCount',
        type: 'integer'
      },
      {
        column: 'contestedPieceCount',
        type: 'integer'
      },
      {
        column: 'formalExamStatus',
        type: 'chip',
        options: {
          isTranslated: true,
          levelMapping: {
            ONGOING: 'inProcess',
            CONFORM: 'success',
            NOT_CONFORM: 'error'
          }
        }
      },
      {
        column: 'materialExamStatus',
        type: 'chip',
        options: {
          isTranslated: true,
          levelMapping: {
            ONGOING: 'inProcess',
            CONFORM: 'success',
            NOT_CONFORM: 'error'
          }
        }
      },
      {
        column: 'validationStatus',
        type: 'chip',
        options: {
          isTranslated: true,
          levelMapping: {
            ONGOING: 'inProcess',
            CONFORM: 'success',
            NOT_CONFORM: 'error'
          }
        }
      },
      {
        column: 'immediateCompliance',
        type: 'chip',
        options: {
          isTranslated: true,
          levelMapping: {
            null: 'inProcess',
            true: 'warning',
            false: 'error'
          }
        }
      },
      {
        column: 'documentCount',
        type: 'text'
      }
    ],
    mainColumn: 'materialExamStatus',
    whichColumnFillsWidth: 'last',
    primaryAction: {
      handler: data => {
        this.openEditComplaintDialog(data.rowData.complaintId.toString());
      }
    },
    secondaryActions: [
      {
        type: 'documents',
        handler: data => {
          this.viewComplaintDocuments(data.rowData.positionId.toString(), data.rowData.positionNumber);
        }
      }
    ],
    i18ns: 'i18n.prezius.validation.complaints.table',
    uid: 'complaints.table',
    emptyStateView: {
      action: false
    }
  };

  private formalExams: FormalExam[] = [];
  private materialExams: MaterialExam[] = [];
  private validations: Validation[] = [];
  private complaints: Complaint[] = [];
  protected orderBusinessId: string = this.activatedRoute.snapshot.data.formalExams[0].orderBusinessId;

  examConfig$: Observable<QdPageConfig> = this.translateService
    .stream('i18n.prezius.validation.order', {
      orderBusinessId: this.orderBusinessId
    })
    .pipe(
      map(title => ({
        title: {
          i18n: title
        },
        pageType: 'custom'
      }))
    );

  formalExamConfig: QdSectionConfig = {
    title: { i18n: 'i18n.prezius.validation.formalExams.table.title' },
    actions: [
      {
        type: 'addNew',
        icon: 'barcodeScan',
        label: { i18n: '' },
        handler: () => this.openQrScanDialog('formalExam')
      }
    ]
  };

  materialExamConfig: QdSectionConfig = {
    title: { i18n: 'i18n.prezius.validation.materialExams.table.title' },
    actions: [
      {
        type: 'addNew',
        icon: 'barcodeScan',
        label: { i18n: '' },
        handler: () => this.openQrScanDialog('materialExam')
      }
    ]
  };

  validationConfig: QdSectionConfig = {
    title: { i18n: 'i18n.prezius.validation.validations.table.title' },
    actions: [
      {
        type: 'addNew',
        icon: 'barcodeScan',
        label: { i18n: '' },
        handler: () => this.openQrScanDialog('validation')
      }
    ]
  };

  complainConfig: QdSectionConfig = {
    title: { i18n: 'i18n.prezius.validation.complaints.table.title' }
  };

  ngOnInit(): void {
    this.configureValidationTable();

    this.formalExamsTableData = this.formalExamService.formalExams$;

    this.formalExamService.formalExams$.subscribe((formalExams: FormalExam[]): void => {
      this.formalExams = formalExams;
      this.orderBusinessId = formalExams[0].orderBusinessId;
    });

    this.updateMaterialExamData();
    this.translateService.onLangChange.subscribe((): void => {
      this.updateMaterialExamData();
    });
    this.materialExamService.materialExams$.subscribe((materialExams: MaterialExam[]): void => {
      this.materialExams = materialExams;
    });

    this.validationService.validations$.subscribe((validations: Validation[]): void => {
      this.validations = validations;
    });

    this.complaintTableData = this.complaintService.complaints$.pipe(
      map((complaints: Complaint[]) =>
        complaints.map((complaint: Complaint) => ({
          complaintId: complaint.complaintId,
          positionId: complaint.positionId,
          positionNumber: complaint.positionNumber,
          contestedBatchCount: complaint.contestedBatchCount ?? '-',
          contestedPieceCount: complaint.contestedPieceCount ?? '-',
          formalExamStatus: complaint.formalExamStatus,
          materialExamStatus: complaint.materialExamStatus,
          validationStatus: complaint.validationStatus,
          immediateCompliance:
            complaint.immediateCompliance === null ? 'null' : complaint.immediateCompliance.toString(),
          documentCount: complaint.documentCount
        }))
      )
    );
    this.complaintService.complaints$.subscribe((complaints: Complaint[]): void => {
      this.complaints = complaints;
    });

    // Load the tab specified in the URL.
    this.activatedRoute.queryParams.subscribe((params: Params): void => {
      if (params['pos'] && params['context']) {
        const examToOpen: Exam = this.getExamByPositionNumber(params['pos'], params['context']);
        if (!examToOpen) {
          return;
        }
        this.openExamDialog(examToOpen, params['context']);
      }
    });

    this.translateService.onLangChange.subscribe((): void => {
      this.updateMaterialExamData();
    });
  }

  get defaultTabIndex() {
    return this.activatedRoute.snapshot.queryParams['tab-index'] || 0;
  }

  get showComplaintTab(): boolean {
    return this.complaints.length > 0;
  }

  get isValidationTabDisabled(): boolean {
    return false;
    // TODO: Disabled state change is not working properly on Quadrel's side. Uncomment the logic below when it's fixed.
    // return this.validations.every(validation => !this.canPositionBeValidated(validation.positionId));
  }

  updateMaterialExamData(): void {
    const translatedRecommendedLabel = this.translateService.instant(
      'i18n.prezius.validation.materialExams.recommended'
    );

    this.materialExamsTableData = this.materialExamService.materialExams$.pipe(
      map((materialExams: MaterialExam[]) =>
        materialExams.map((materialExam: MaterialExam) => ({
          id: materialExam.id,
          positionNumber: materialExam.positionNumber,
          status: materialExam.status,
          screeningTestCount:
            materialExam.status != ExamStatus.ONGOING
              ? materialExam.screeningTestCount
              : translatedRecommendedLabel + ': ' + materialExam.recommendedScreeningTestCount,
          analysisRequired: materialExam.destructiveAnalysisRequired
        }))
      )
    );
  }

  private openEditFormalExamDialog(formalExamId: string): void {
    const formalExam: FormalExam = this.formalExams.find(
      (formalExam: FormalExam): boolean => formalExam.id.toString() === formalExamId
    );
    const title: string = `
    ${this.translateService.instant('i18n.prezius.validation.formalExams.title')} -
    ${this.translateService.instant('i18n.prezius.validation.formalExams.position')} ${formalExam.positionNumber}`;
    const config: QdDialogConfig = {
      data: formalExam,
      dialogSize: QdDialogSize.Default,
      title: {
        i18n: title
      }
    };

    this.dialogService.open(FormalExamFormComponent, config);
  }

  public openEditMaterialExamDialog(materialExamId: string): void {
    const materialExam: MaterialExam = this.materialExams.find(
      (materialExam: MaterialExam): boolean => materialExam.id.toString() === materialExamId
    );
    const title: string = `
    ${this.translateService.instant('i18n.prezius.validation.materialExams.title')} -
    ${this.translateService.instant('i18n.prezius.validation.materialExams.position')} ${materialExam.positionNumber}`;

    const config: QdDialogConfig = {
      data: {
        materialExam
      },
      dialogSize: QdDialogSize.Default,
      title: {
        i18n: title
      }
    };

    this.dialogService.open(MaterialExamFormComponent, config);
  }

  public openEditValidationDialog(validationId: string): void {
    const validation: Validation = this.validations.find(
      (validation: Validation): boolean => validation.id.toString() === validationId
    );
    const title: string = `
    ${this.translateService.instant('i18n.prezius.validation.validations.title')} -
    ${this.translateService.instant('i18n.prezius.validation.validations.form.position')} ${validation.positionNumber}`;

    const config: QdDialogConfig = {
      data: {
        validation
      },
      dialogSize: QdDialogSize.Default,
      title: {
        i18n: title
      }
    };

    this.dialogService.open(ValidationFormComponent, config);
  }

  private openEditComplaintDialog(complaintId: string): void {
    const complaint: Complaint = this.complaints.find(
      (complaint: Complaint): boolean => complaint.complaintId.toString() === complaintId
    );
    const title: string = `
    ${this.translateService.instant('i18n.prezius.validation.complaints.title')} -
    ${this.translateService.instant('i18n.prezius.validation.complaints.position')} ${complaint.positionNumber}
    `;

    const config: QdDialogConfig = {
      data: complaint,
      dialogSize: QdDialogSize.Default,
      title: {
        i18n: title
      }
    };

    this.dialogService.open(ComplaintFormComponent, config);
  }

  viewComplaintDocuments(positionId: string, positionNumber): void {
    const backUrl: string = encodeURIComponent(btoa(this.addOrReplaceTabIndexToUrl(window.location.href, 2)));
    document.location.href = `${serviceBaseURLs.input}views/complaint-inputs?correlation-id=${positionId}&back=${backUrl}&pos=${positionNumber}`;
  }

  private addOrReplaceTabIndexToUrl(url: string, tabIndex: number): string {
    const urlSegments: string[] = url.split('?');
    const queryParams: string[] = urlSegments[1].split('&');
    const tabIndexQueryParam: string = queryParams.find((queryParam: string) => queryParam.startsWith('tab-index'));
    if (tabIndexQueryParam) {
      return url.replace(tabIndexQueryParam, 'tab-index=' + tabIndex);
    }

    return url + '&tab-index=' + tabIndex;
  }

  private getExamByPositionNumber(positionNumber: string, context: QrScanContext): Exam {
    let exams: Exam[] = [];
    switch (context) {
      case 'formalExam':
        exams = this.formalExams;
        break;
      case 'materialExam':
        exams = this.materialExams;
        break;
      case 'validation':
        exams = this.validations;
        break;
    }
    return exams.find((exam: Exam): boolean => exam.positionNumber.toString() === positionNumber);
  }

  private openExamDialog(examToOpen: FormalExam | MaterialExam | Validation, context: QrScanContext): void {
    switch (context) {
      case 'formalExam':
        this.qdTabs?.selectTab(this.examsTab);
        this.openEditFormalExamDialog(examToOpen.id.toString());
        break;
      case 'materialExam':
        this.qdTabs?.selectTab(this.examsTab);
        this.openEditMaterialExamDialog(examToOpen.id.toString());
        break;
      case 'validation':
        this.qdTabs?.selectTab(this.validationsTab);
        this.openEditValidationDialog(examToOpen.id.toString());
        break;
    }
  }

  openQrScanDialog(qrScanContext: QrScanContext): void {
    this.dialogService
      .open(QrScanDialogComponent, {
        title: { i18n: 'i18n.prezius.validation.qrScanDialog.title' }
      })
      .closed.subscribe((dialogResult: QrScanDialogResult | string): void => {
        if (!dialogResult || typeof dialogResult === 'string') {
          return;
        }
        if (this.validationService.orderId != dialogResult.orderId) {
          this.router.navigate(['views/exams'], {
            queryParams: {
              'order-id': dialogResult.orderId,
              pos: dialogResult.positionNumber,
              context: qrScanContext
            }
          });
          return;
        }
        const examToOpen = this.getExamByPositionNumber(dialogResult.positionNumber, qrScanContext);
        if (!examToOpen) {
          return;
        }
        this.openExamDialog(examToOpen, qrScanContext);
      });
  }

  private canPositionBeValidated(positionId: string): boolean {
    const validation: Validation = this.validations.find(
      (validation: Validation): boolean => validation.positionId === positionId
    );
    const formalExam: FormalExam = this.formalExams.find(
      (formalExam: FormalExam): boolean => formalExam.positionId === positionId
    );
    const materialExam: MaterialExam = this.materialExams.find(
      (materialExam: MaterialExam): boolean => materialExam.positionId === positionId
    );

    return (
      ExamsComponent.PARALLEL_VALIDATION_RISK_PROFILES.includes(validation.orderRiskProfile) ||
      (formalExam.status != ExamStatus.ONGOING && materialExam.status != ExamStatus.ONGOING)
    );
  }

  private configureValidationTable(): void {
    this.validationsTableData = this.validationService.validations$.pipe(
      map((validations: Validation[]) =>
        validations.map((validation: Validation) => ({
          ...validation,
          certificateCheckStatus: this.calculateIconForCertificate(validation),
          orderLinkText: validation?.analysisOrderReference?.orderBusinessId
        }))
      )
    );
  }

  private calculateIconForCertificate(validation: Validation): string {
    let icon: string;
    switch (validation.certificateCheckStatus) {
      case CertificateCheckStatus.CHECK_NOT_REQUIRED:
        icon = '';
        break;
      case CertificateCheckStatus.CHECK_REQUIRED:
        icon = 'documentUnknown';
        break;
      case CertificateCheckStatus.CERTIFICATE_UPLOADED:
        icon = 'task';
        break;
      case CertificateCheckStatus.CERTIFICATE_CHECKED:
        icon = 'checkmark';
        break;
    }
    return icon;
  }

  private redirectToAnalysisOrderDetailsView(validation: any) {
    if (validation?.analysisOrderReference?.orderId) {
      const analysisOrderDetailsViewLink = `${serviceBaseURLs.order}analysis-orders/${validation.analysisOrderReference.orderId}/details`;
      window.open(analysisOrderDetailsViewLink, '_blank');
    }
  }
}
