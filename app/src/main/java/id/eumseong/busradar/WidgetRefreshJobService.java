package id.eumseong.busradar;

import android.app.job.JobParameters;
import android.app.job.JobService;

/**
 * Lapis ketiga refresh widget (v3.23): job periodik persisten 15 menit.
 * Menghitung ulang widget dan menghidupkan lagi rantai alarm per menit
 * bila rantai itu mati ditunda hemat baterai vivo/Doze.
 */
public class WidgetRefreshJobService extends JobService {
    @Override
    public boolean onStartJob(JobParameters params) {
        WidgetRefreshScheduler.schedule(this);
        WidgetDataRefresher.refresh(this);
        jobFinished(params, false);
        return false;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return false;
    }
}
