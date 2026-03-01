export type LeadStatus =
    | 'NEW'
    | 'CONTACTED'
    | 'QUALIFIED'
    | 'PROPOSAL_SENT'
    | 'NEGOTIATION'
    | 'WON'
    | 'LOST'
    | 'ARCHIVED';

export type LeadSource =
    | 'WEBSITE'
    | 'PHONE'
    | 'EMAIL'
    | 'WHATSAPP'
    | 'FACEBOOK'
    | 'INSTAGRAM'
    | 'GOOGLE_ADS'
    | 'REFERRAL'
    | 'WALK_IN'
    | 'OTHER';

export type LeadQualification =
    | 'UNQUALIFIED'
    | 'WORKING'
    | 'QUALIFIED'
    | 'HIGHLY_QUALIFIED';

export type LeadTemperature = 'COLD' | 'WARM' | 'HOT';

export interface Lead {
    id: string;
    tenantId: string;
    firstName: string;
    lastName: string;
    email: string;
    phone: string;
    alternativePhone: string | null;
    status: LeadStatus;
    source: LeadSource;
    notes: string | null;
    interestedVehicleType: string | null;
    budgetMin: number | null;
    budgetMax: number | null;
    financingNeeded: boolean;
    score: number;
    qualification: LeadQualification;
    assignedToId: string | null;
    vehicleId: string | null;
    vehicleMake: string | null;
    vehicleModel: string | null;
    vehiclePrice: number | null;
    lastContactDate: string | null;
    nextFollowupDate: string | null;
    conversionDate: string | null;
    tags: string[];
    createdAt: string;
    updatedAt: string;
    createdBy: string | null;
    updatedBy: string | null;
}

export interface LeadFilter {
    status?: LeadStatus;
    source?: LeadSource;
    qualification?: LeadQualification;
    assignedToId?: string;
    search?: string;
}

export const LEAD_STATUS_LABELS: Record<LeadStatus, string> = {
    NEW: 'New',
    CONTACTED: 'Contacted',
    QUALIFIED: 'Qualified',
    PROPOSAL_SENT: 'Proposal Sent',
    NEGOTIATION: 'Negotiation',
    WON: 'Won',
    LOST: 'Lost',
    ARCHIVED: 'Archived',
};

export const LEAD_SOURCE_LABELS: Record<LeadSource, string> = {
    WEBSITE: 'Website',
    PHONE: 'Phone',
    EMAIL: 'Email',
    WHATSAPP: 'WhatsApp',
    FACEBOOK: 'Facebook',
    INSTAGRAM: 'Instagram',
    GOOGLE_ADS: 'Google Ads',
    REFERRAL: 'Referral',
    WALK_IN: 'Walk-in',
    OTHER: 'Other',
};

export const KANBAN_COLUMNS: LeadStatus[] = [
    'NEW',
    'CONTACTED',
    'QUALIFIED',
    'PROPOSAL_SENT',
    'NEGOTIATION',
    'WON',
];
