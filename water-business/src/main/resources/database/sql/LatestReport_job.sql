USE [msdb]
GO

/****** Object:  Job [LatestReport]    Script Date: 2021/4/16 22:15:30 ******/
BEGIN TRANSACTION
DECLARE @ReturnCode INT
SELECT @ReturnCode = 0
/****** Object:  JobCategory [[Uncategorized (Local)]]    Script Date: 2021/4/16 22:15:31 ******/
IF NOT EXISTS (SELECT name FROM msdb.dbo.syscategories WHERE name=N'[Uncategorized (Local)]' AND category_class=1)
BEGIN
EXEC @ReturnCode = msdb.dbo.sp_add_category @class=N'JOB', @type=N'LOCAL', @name=N'[Uncategorized (Local)]'
IF (@@ERROR <> 0 OR @ReturnCode <> 0) GOTO QuitWithRollback

END

DECLARE @jobId BINARY(16)
EXEC @ReturnCode =  msdb.dbo.sp_add_job @job_name=N'LatestReport',
		@enabled=1,
		@notify_level_eventlog=0,
		@notify_level_email=0,
		@notify_level_netsend=0,
		@notify_level_page=0,
		@delete_level=0,
		@description=N'无描述。',
		@category_name=N'[Uncategorized (Local)]',
		@owner_login_name=N'LAPTOP-KBV082MS\11530', @job_id = @jobId OUTPUT
IF (@@ERROR <> 0 OR @ReturnCode <> 0) GOTO QuitWithRollback
/****** Object:  Step [LatestReport]    Script Date: 2021/4/16 22:15:31 ******/
EXEC @ReturnCode = msdb.dbo.sp_add_jobstep @job_id=@jobId, @step_name=N'LatestReport',
		@step_id=1,
		@cmdexec_success_code=0,
		@on_success_action=1,
		@on_success_step_id=0,
		@on_fail_action=2,
		@on_fail_step_id=0,
		@retry_attempts=0,
		@retry_interval=0,
		@os_run_priority=0, @subsystem=N'TSQL',
		@command=N'delete from bixww_latest_report;

insert into bixww_latest_report (stcd,stnm,figure,type,tm,lgtd,lttd)
select a.stcd,ltrim(rtrim(c.stnm)) as stnm,a.drp,c.sttp,a.tm,c.lgtd,c.lttd  from st_pptn_r a,(
select stcd,max(tm) as tm from st_pptn_r group by stcd ) as b,st_stbprp_b c
where a.stcd = b.stcd and a.tm = b.tm and a.stcd = c.stcd;

insert into bixww_latest_report (stcd,figure,figure_a,tm,stnm,type,lgtd,lttd)
select a.stcd,a.z,a.q,a.tm,ltrim(rtrim(c.stnm)) as stnm,c.sttp,c.lgtd,c.lttd from st_river_r a,(
select stcd,max(tm) as tm from st_river_r group by stcd ) as b,st_stbprp_b c
where a.stcd = b.stcd and a.tm = b.tm and a.stcd = c.stcd

',
		@database_name=N'hyits',
		@flags=0
IF (@@ERROR <> 0 OR @ReturnCode <> 0) GOTO QuitWithRollback
EXEC @ReturnCode = msdb.dbo.sp_update_job @job_id = @jobId, @start_step_id = 1
IF (@@ERROR <> 0 OR @ReturnCode <> 0) GOTO QuitWithRollback
EXEC @ReturnCode = msdb.dbo.sp_add_jobschedule @job_id=@jobId, @name=N'every1h',
		@enabled=1,
		@freq_type=4,
		@freq_interval=1,
		@freq_subday_type=8,
		@freq_subday_interval=1,
		@freq_relative_interval=0,
		@freq_recurrence_factor=0,
		@active_start_date=20210416,
		@active_end_date=99991231,
		@active_start_time=200,
		@active_end_time=235959,
		@schedule_uid=N'7b3705f4-3929-4fd0-ad43-1936a19873e9'
IF (@@ERROR <> 0 OR @ReturnCode <> 0) GOTO QuitWithRollback
EXEC @ReturnCode = msdb.dbo.sp_add_jobserver @job_id = @jobId, @server_name = N'(local)'
IF (@@ERROR <> 0 OR @ReturnCode <> 0) GOTO QuitWithRollback
COMMIT TRANSACTION
GOTO EndSave
QuitWithRollback:
    IF (@@TRANCOUNT > 0) ROLLBACK TRANSACTION
EndSave:
GO


