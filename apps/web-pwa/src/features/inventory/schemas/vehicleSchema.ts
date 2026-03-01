import { z } from 'zod';

const PLATE_REGEX = /^[A-Z]{3}[0-9][0-9A-Z][0-9]{2}$/;
const CURRENT_YEAR = new Date().getFullYear() + 1;

export const stepBasicSchema = z.object({
    make: z.string().min(2, 'Make is required (min 2 chars)').max(50),
    model: z.string().min(1, 'Model is required').max(50),
    version: z.string().max(50),
    manufacturingYear: z
        .number({ message: 'Required' })
        .int()
        .min(1900, 'Min 1900')
        .max(CURRENT_YEAR, `Max ${CURRENT_YEAR}`),
    modelYear: z
        .number({ message: 'Required' })
        .int()
        .min(1900, 'Min 1900')
        .max(CURRENT_YEAR, `Max ${CURRENT_YEAR}`),
    color: z.string().min(1, 'Color is required'),
});

export const stepTechnicalSchema = z.object({
    fuelType: z.string().min(1, 'Fuel type is required'),
    transmission: z.string().min(1, 'Transmission is required'),
    mileage: z
        .number({ message: 'Required' })
        .int()
        .min(0, 'Min 0'),
    plate: z
        .string()
        .min(1, 'Plate is required')
        .toUpperCase()
        .regex(PLATE_REGEX, 'Invalid Mercosul plate (e.g. ABC1D23)'),
    chassis: z.string().min(1, 'Chassis is required').length(17, 'Must be exactly 17 characters'),
});

export const stepPricingSchema = z.object({
    price: z
        .number({ message: 'Required' })
        .positive('Must be greater than 0'),
    acquisitionCost: z.number().min(0).optional(),
    estimatedReconCost: z.number().min(0).optional(),
    classification: z.enum(['PLATINUM', 'GOLD', 'SILVER', 'BRONZE', 'SCRAP', '']).optional(),
    status: z.enum(['AVAILABLE', 'MAINTENANCE', 'IN_TRANSIT', '']).optional(),
});

export const vehicleFormSchema = stepBasicSchema
    .merge(stepTechnicalSchema)
    .merge(stepPricingSchema);

export type StepBasicData = z.infer<typeof stepBasicSchema>;
export type StepTechnicalData = z.infer<typeof stepTechnicalSchema>;
export type StepPricingData = z.infer<typeof stepPricingSchema>;
export type VehicleFormData = z.infer<typeof vehicleFormSchema>;

export const STEP_SCHEMAS = [stepBasicSchema, stepTechnicalSchema, stepPricingSchema] as const;

export const STEPS = [
    { title: 'Basic Info', description: 'Make, model, year and color' },
    { title: 'Technical', description: 'Fuel, transmission, plate and chassis' },
    { title: 'Pricing', description: 'Price, costs and classification' },
] as const;
