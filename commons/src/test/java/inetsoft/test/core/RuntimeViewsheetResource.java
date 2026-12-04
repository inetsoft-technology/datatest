package inetsoft.test.core;

import inetsoft.analytic.composition.ViewsheetService;
import inetsoft.report.composition.ChangedAssemblyList;
import inetsoft.report.composition.ExpiredSheetException;
import inetsoft.report.composition.RuntimeViewsheet;
import inetsoft.report.internal.table.FormatTableLens2;
import inetsoft.report.io.csv.CSVConfig;
import inetsoft.sree.security.SRPrincipal;
import inetsoft.uql.viewsheet.ComboBoxVSAssembly;
import inetsoft.util.ConfigurationContext;
import inetsoft.web.composer.vs.objects.controller.ComposerVSTableService;
import inetsoft.web.composer.vs.objects.event.ConvertToFreehandTableEvent;
import inetsoft.web.viewsheet.controller.ImportXLSController;
import inetsoft.web.viewsheet.controller.VSCalendarService;
import inetsoft.web.viewsheet.event.ApplySelectionListEvent;
import inetsoft.web.viewsheet.event.ImmutableVSListInputSelectionEvent;
import inetsoft.web.viewsheet.event.calendar.CalendarSelectionEvent;
import inetsoft.web.viewsheet.event.OpenViewsheetEvent;
import inetsoft.web.viewsheet.event.chart.VSChartBrushEvent;
import inetsoft.web.viewsheet.event.chart.VSChartShowDetailsEvent;
import inetsoft.web.viewsheet.event.chart.VSChartZoomEvent;
import inetsoft.web.viewsheet.controller.OpenViewsheetController;
import inetsoft.web.viewsheet.controller.chart.VSChartShowDetailsService;
import inetsoft.web.viewsheet.controller.chart.VSChartBrushService;
import inetsoft.web.viewsheet.controller.chart.VSChartZoomService;
import inetsoft.web.viewsheet.model.RuntimeViewsheetRef;
import inetsoft.web.viewsheet.service.CoreLifecycleService;
import inetsoft.web.viewsheet.service.CommandDispatcher;
import inetsoft.web.viewsheet.service.ExportResponse;
import inetsoft.web.viewsheet.service.VSExportService;
import inetsoft.web.viewsheet.service.VSInputService;
import inetsoft.web.viewsheet.service.VSObjectService;
import inetsoft.web.viewsheet.service.VSSelectionService;

import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Method;
import java.security.Principal;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class RuntimeViewsheetResource {
   public RuntimeViewsheetResource(OpenViewsheetEvent openViewsheetEvent) {
      this.openViewsheetEvent = openViewsheetEvent;
   }

   public void initRuntimeVS(Principal principal) {
      runtimeId = MessageTestUtils.withMockMessageContext(principal, null, openViewsheetEvent,
              (ctx, event) -> openViewsheet(ctx, event));
   }

   private String openViewsheet(MessageTestUtils.MessageContext ctx, OpenViewsheetEvent openViewsheetEvent) {
      try {
         openViewsheetController().openViewsheet(
                 openViewsheetEvent, ctx.getUser(), ctx.getCommandDispatcher(),
                 "http://localhost:8080/sree");
      }
      catch(RuntimeException e) {
         throw e;
      }
      catch(Exception e) {
         throw new RuntimeException("Failed to open viewsheet", e);
      }
      return runtimeViewsheetRef().getRuntimeId();
   }

   public RuntimeViewsheet getRuntimeViewsheet(Principal principal) {
      try {
         return runtimeId == null ?
                 null : viewsheetService().getViewsheet(runtimeId, principal);
      }
      catch(RuntimeException e) {
         throw e;
      }
      catch(Exception e) {
         throw new RuntimeException("Failed to get runtime viewsheet", e);
      }
   }

   public void exportVS(int format, boolean match, boolean expandSelections, boolean current,
                        boolean previewPrintLayout, boolean print, String[] bookmarks,
                        boolean embedded, boolean onlyDataComponents, CSVConfig csvConfig, ExportResponse response, SRPrincipal principal) throws Exception {
      runtimeViewsheet = getRuntimeViewsheet(principal);
      try {
         vsExportService().exportViewsheet(runtimeViewsheet, format, match,
                 expandSelections, current, previewPrintLayout, print, bookmarks, embedded, onlyDataComponents, csvConfig, response, principal);
      }
      catch(RuntimeException e) {
         throw e;
      }
      catch(Exception e) {
         throw new RuntimeException("Failed to export viewsheet", e);
      }
   }

   /**
    * convert a table|crosstab to freehand
    *
    * @param principal
    * @param aname
    */
   public void convertToFreehand(SRPrincipal principal, String aname) {
      convertToFreehand(principal, aname, true);
   }

   /**
    * @param confirmed the event's confirmed flag; when false the service first runs
    *                  VSEventUtil.fixAggregateInfo for crosstabs
    */
   public void convertToFreehand(SRPrincipal principal, String aname, boolean confirmed) {
      runtimeViewsheet = getRuntimeViewsheet(principal);
      ConvertToFreehandTableEvent cevent = new ConvertToFreehandTableEvent();
      cevent.setName(aname);
      cevent.setConfirmed(confirmed);
      CommandDispatcher commandDispatcher = MessageTestUtils.createNoOpCommandDispatcher(principal);
      try {
         composerVSTableService().convertToFreehandTable(runtimeId, cevent, principal,
                 "http://localhost:8080/sree", commandDispatcher);
      }
      catch(RuntimeException e) {
         throw e;
      }
      catch(Exception e) {
         throw new RuntimeException("Failed to convert freehand", e);
      }
   }

   public void refreshViewsheet(SRPrincipal principal) {
      runtimeViewsheet = getRuntimeViewsheet(principal);
      CommandDispatcher commandDispatcher = MessageTestUtils.createNoOpCommandDispatcher(principal);
      try {
         coreLifecycleService().refreshViewsheet(runtimeViewsheet, runtimeId, null,
                 commandDispatcher, true, true, true, new ChangedAssemblyList(true));
      }
      catch(Exception e) {
         throw new RuntimeException("Failed to refresh viewsheet", e);
      }
   }

   public void processImportXLS(SRPrincipal principal, MultipartFile multipartFile) {
      runtimeViewsheet = getRuntimeViewsheet(principal);
      ImportXLSController importXLSController = importXLSController();
      CommandDispatcher commandDispatcher = MessageTestUtils.createNoOpCommandDispatcher(principal);
      try {
         importXLSController.uploadExcelFile(runtimeId, "xlsx", multipartFile, principal);
         
         MessageTestUtils.withMockMessageContext(principal, runtimeId, (Runnable) () -> {
            try {
               importXLSController.processXLSUpload("xlsx", "http://localhost:8080/sree",
                       principal, commandDispatcher);
            }
            catch(Exception e) {
               throw new RuntimeException("Failed to process XLS import", e);
            }
         });
         runtimeViewsheet = getRuntimeViewsheet(principal);
      }
      catch(Exception e) {
         throw new RuntimeException("Failed to process XLS import", e);
      }
   }

   /**
    * show detail on chart
    *
    * @param event
    * @param assemblyName
    * @param principal
    */
   public FormatTableLens2 showDetailOnChart(VSChartShowDetailsEvent event, String assemblyName, SRPrincipal principal) throws Exception {
      runtimeViewsheet = getRuntimeViewsheet(principal);
      Method method = VSChartShowDetailsService.class.getDeclaredMethod("getShowDetailDatas", VSChartShowDetailsEvent.class,
              RuntimeViewsheet.class, String.class, Principal.class);
      method.setAccessible(true);
      return (FormatTableLens2) method.invoke(vsChartShowDetailsService(), event,
              runtimeViewsheet, assemblyName, principal);
   }


   /**
    * brush on chart
    */
   public void brushOnChart(VSChartBrushEvent event, SRPrincipal principal) throws Exception {
      runtimeViewsheet = getRuntimeViewsheet(principal);
      CommandDispatcher commandDispatcher = MessageTestUtils.createNoOpCommandDispatcher(principal);
      vsChartBrushService().eventHandler(runtimeId, event,
              "http://localhost:8080/sree", principal, commandDispatcher);
   }

   /**
    * Zoom on or exclude chart points (VSChartZoomEvent.setExclude), as the viewer's zoom and exclude
    * actions do.
    */
   public void zoomOnChart(VSChartZoomEvent event, SRPrincipal principal) throws Exception {
      runtimeViewsheet = getRuntimeViewsheet(principal);
      CommandDispatcher commandDispatcher = MessageTestUtils.createNoOpCommandDispatcher(principal);
      vsChartZoomService().eventHandler(runtimeId, event,
              "http://localhost:8080/sree", principal, commandDispatcher);
   }

   /**
    * Apply a selection to a selection list or tree, as the viewer does when a user clicks items
    * (VSSelectionListController -> VSSelectionService.applySelection).
    */
   public void applySelection(String assemblyName, ApplySelectionListEvent event,
                              SRPrincipal principal)
   {
      CommandDispatcher commandDispatcher = MessageTestUtils.createNoOpCommandDispatcher(principal);

      try {
         vsSelectionService().applySelection(runtimeId, assemblyName, event, principal,
                 commandDispatcher, "http://localhost:8080/sree");
      }
      catch(RuntimeException e) {
         throw e;
      }
      catch(Exception e) {
         throw new RuntimeException("Failed to apply the selection of " + assemblyName, e);
      }
   }

   /**
    * Apply the dates of a calendar, as the viewer does when a user picks days, weeks, months or
    * years (VSCalendarController -> VSCalendarService.applyCalendar).
    */
   public void applyCalendar(String assemblyName, CalendarSelectionEvent event,
                             SRPrincipal principal)
   {
      CommandDispatcher commandDispatcher = MessageTestUtils.createNoOpCommandDispatcher(principal);

      try {
         springBean(VSCalendarService.class).applyCalendar(runtimeId, assemblyName, event,
                 principal, commandDispatcher, "http://localhost:8080/sree");
      }
      catch(RuntimeException e) {
         throw e;
      }
      catch(Exception e) {
         throw new RuntimeException("Failed to apply the dates of " + assemblyName, e);
      }
   }

   /**
    * Set the value of an input assembly (combo box, radio button, check box, text input, slider,
    * spinner), as the viewer does when a user picks or types a value: VSInputService.applySelection
    * for a combo box (it converts a calendar value first), singleApplySelection for the others. value
    * is what the browser sends: a string, a number as JSON reads it (Integer, Long or Double), an
    * array for a check box, null for nothing. VSInputService is not a bean of the test context; it is
    * made once, as in the vsscript specs, without its editor-only dependencies.
    */
   public void applyInput(String assemblyName, Object value, SRPrincipal principal) {
      runtimeViewsheet = getRuntimeViewsheet(principal);
      CommandDispatcher commandDispatcher = MessageTestUtils.createNoOpCommandDispatcher(principal);

      if(inputService == null) {
         inputService = new VSInputService(springBean(VSObjectService.class), coreLifecycleService(),
                 viewsheetService(), null, null, null, null, null, null, null);
      }

      VSInputService input = inputService;
      boolean combo = runtimeViewsheet.getViewsheet().getAssembly(assemblyName) instanceof ComboBoxVSAssembly;

      MessageTestUtils.withMockMessageContext(principal, runtimeId, () -> {
         try {
            if(combo) {
               input.applySelection(runtimeId, ImmutableVSListInputSelectionEvent.builder()
                       .assemblyName(assemblyName).value(value).build(), principal, commandDispatcher,
                       "http://localhost:8080/sree");
            }
            else {
               input.singleApplySelection(runtimeId, assemblyName, value, principal, commandDispatcher,
                       "http://localhost:8080/sree");
            }
         }
         catch(RuntimeException e) {
            throw e;
         }
         catch(Exception e) {
            throw new RuntimeException("Failed to apply the value of " + assemblyName, e);
         }

         return null;
      });
   }

   /**
    * Refresh the heartbeat of the runtime viewsheet every minute, as the viewer does while a
    * viewsheet is open (TouchAssetService.touchAsset), until stopHeartbeat is called. Without
    * it the recycle task disposes a runtime sheet whose last heartbeat is older than
    * RuntimeSheet.getHeartbeatTimeout (3 minutes). See RuntimeWorksheetResource.startHeartbeat.
    */
   public synchronized void startHeartbeat(Principal principal) {
      stopHeartbeat();

      if(runtimeId == null) {
         return;
      }

      final String id = runtimeId;
      final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(r -> {
         Thread thread = new Thread(r, "datatest-vs-heartbeat");
         thread.setDaemon(true);
         return thread;
      });
      heartbeat = executor;
      executor.scheduleAtFixedRate(() -> {
         try {
            viewsheetService().getViewsheet(id, principal).access(false);
         }
         catch(ExpiredSheetException e) {
            // closed or already disposed: nothing left to keep alive
            System.err.println("Heartbeat of viewsheet " + id + " stopped: the viewsheet has expired");
            executor.shutdown();
         }
         catch(Exception e) {
            System.err.println("Heartbeat of viewsheet " + id + " failed: " + e);
         }
      }, HEARTBEAT_SECONDS, HEARTBEAT_SECONDS, TimeUnit.SECONDS);
   }

   /**
    * Stop refreshing the heartbeat; the runtime viewsheet is then recycled as usual.
    */
   public synchronized void stopHeartbeat() {
      if(heartbeat != null) {
         heartbeat.shutdownNow();
         heartbeat = null;
      }
   }

   /**
    * Stop the heartbeat and close the runtime viewsheet, as the viewer does when its tab is
    * closed, so that it is not kept until it expires.
    */
   public synchronized void close(Principal principal) {
      stopHeartbeat();

      if(runtimeId != null) {
         try {
            viewsheetService().closeViewsheet(runtimeId, principal);
         }
         catch(Exception e) {
            System.err.println("Failed to close viewsheet " + runtimeId + ": " + e);
         }

         runtimeId = null;
      }
   }

   private VSSelectionService vsSelectionService() {
      return springBean(VSSelectionService.class);
   }

   private ViewsheetService viewsheetService() {
      return springBean(ViewsheetService.class);
   }

   private OpenViewsheetController openViewsheetController() {
      return springBean(OpenViewsheetController.class);
   }

   private RuntimeViewsheetRef runtimeViewsheetRef() {
      return springBean(RuntimeViewsheetRef.class);
   }

   private VSExportService vsExportService() {
      return springBean(VSExportService.class);
   }

   private CoreLifecycleService coreLifecycleService() {
      return springBean(CoreLifecycleService.class);
   }

   private ImportXLSController importXLSController() {
      return springBean(ImportXLSController.class);
   }

   private ComposerVSTableService composerVSTableService() {
      return springBean(ComposerVSTableService.class);
   }

   private VSChartShowDetailsService vsChartShowDetailsService() {
      return springBean(VSChartShowDetailsService.class);
   }

   private VSChartBrushService vsChartBrushService() {
      return springBean(VSChartBrushService.class);
   }

   private VSChartZoomService vsChartZoomService() {
      return springBean(VSChartZoomService.class);
   }

   private <T> T springBean(Class<T> type) {
      return ConfigurationContext.getContext().getSpringBean(type);
   }

   private static final long HEARTBEAT_SECONDS = 60;
   private final OpenViewsheetEvent openViewsheetEvent;
   private ScheduledExecutorService heartbeat;
   private RuntimeViewsheet runtimeViewsheet;
   private String runtimeId;
   private VSInputService inputService;
}
