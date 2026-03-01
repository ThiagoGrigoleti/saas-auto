import { cn } from '@/lib/cn';
import { Check } from 'lucide-react';

interface StepperProps {
    steps: ReadonlyArray<{ title: string; description: string }>;
    currentStep: number;
}

export function Stepper({ steps, currentStep }: StepperProps) {
    return (
        <nav className="flex items-center gap-2">
            {steps.map((step, index) => {
                const completed = index < currentStep;
                const active = index === currentStep;

                return (
                    <div key={step.title} className="flex items-center gap-2">
                        {index > 0 && (
                            <div
                                className={cn(
                                    'h-px w-8 transition-colors',
                                    completed ? 'bg-primary' : 'bg-border'
                                )}
                            />
                        )}
                        <div className="flex items-center gap-3">
                            <div
                                className={cn(
                                    'flex h-8 w-8 items-center justify-center rounded-full text-xs font-semibold transition-colors',
                                    completed && 'bg-primary text-white',
                                    active && 'bg-primary text-white',
                                    !completed && !active && 'bg-slate-100 text-muted'
                                )}
                            >
                                {completed ? <Check size={14} /> : index + 1}
                            </div>
                            <div className="hidden sm:block">
                                <p className={cn(
                                    'text-sm font-medium',
                                    active ? 'text-foreground' : 'text-muted'
                                )}>
                                    {step.title}
                                </p>
                                <p className="text-xs text-muted">{step.description}</p>
                            </div>
                        </div>
                    </div>
                );
            })}
        </nav>
    );
}
