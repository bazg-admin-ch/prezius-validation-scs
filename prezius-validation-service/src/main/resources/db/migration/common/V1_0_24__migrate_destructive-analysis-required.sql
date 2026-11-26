update material_exam set destructive_analysis_required = analysis_count > 0
                     where destructive_analysis_required = false or destructive_analysis_required is null;
