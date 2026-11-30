package inetsoft.test.core;

import inetsoft.report.composition.ExpiredSheetException;
import inetsoft.report.composition.RuntimeWorksheet;
import inetsoft.report.composition.WorksheetService;
import inetsoft.util.ConfigurationContext;
import inetsoft.web.composer.model.ws.ImportCSVDialogModel;
import inetsoft.web.composer.ws.OpenWorksheetController;
import inetsoft.web.composer.ws.dialog.ImportCSVDialogController;
import inetsoft.web.composer.ws.event.OpenWorksheetEvent;
import inetsoft.web.viewsheet.model.RuntimeViewsheetRef;
import inetsoft.web.viewsheet.service.CommandDispatcher;

import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.HashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class RuntimeWorksheetResource {
   public RuntimeWorksheetResource(OpenWorksheetEvent openWorksheetEvent) {
      this.openWorksheetEvent = openWorksheetEvent;
   }
   
   public void initRuntimeWS(Principal principal) {
      runtimeId = MessageTestUtils.withMockMessageContext(principal, null, openWorksheetEvent,
              (ctx, event) -> openWorksheet(ctx, event));
   }
   
   private String openWorksheet(MessageTestUtils.MessageContext ctx, OpenWorksheetEvent openWorksheetEvent) {
      try {
         openWorksheetController().openWorksheet(openWorksheetEvent, ctx.getUser(),
                 ctx.getCommandDispatcher());
      }
      catch(RuntimeException e) {
         throw e;
      }
      catch(Exception e) {
         throw new RuntimeException("Failed to open worksheet", e);
      }
      return runtimeViewsheetRef().getRuntimeId();
   }
   
   public RuntimeWorksheet getRuntimeWorksheet(Principal principal) {
      try {
         if(runtimeId == null) {
            return null;
         }
         WorksheetService worksheetService = worksheetService();
         if(worksheetService == null) {
            throw new IllegalStateException("WorksheetService is not initialized.");
         }
         return worksheetService.getWorksheet(runtimeId, principal);
      }
      catch(RuntimeException e) {
         throw e;
      }
      catch(Exception e) {
         throw new RuntimeException("Failed to get runtime worksheet", e);
      }
   }
   
   /**
    * Refresh the heartbeat of the runtime worksheet every minute, as the composer does while a
    * worksheet is open (TouchAssetService.touchAsset), until stopHeartbeat is called. Without
    * it the recycle task disposes a runtime sheet whose last heartbeat is older than
    * RuntimeSheet.getHeartbeatTimeout (3 minutes), and an export that runs longer fails.
    */
   public synchronized void startHeartbeat(Principal principal) {
      stopHeartbeat();

      if(runtimeId == null) {
         return;
      }

      final String id = runtimeId;
      final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(r -> {
         Thread thread = new Thread(r, "datatest-ws-heartbeat");
         thread.setDaemon(true);
         return thread;
      });
      heartbeat = executor;
      executor.scheduleAtFixedRate(() -> {
         try {
            worksheetService().getSheet(id, principal).access(false);
         }
         catch(ExpiredSheetException e) {
            // closed or already disposed: nothing left to keep alive
            System.err.println("Heartbeat of worksheet " + id + " stopped: the worksheet has expired");
            executor.shutdown();
         }
         catch(Exception e) {
            System.err.println("Heartbeat of worksheet " + id + " failed: " + e);
         }
      }, HEARTBEAT_SECONDS, HEARTBEAT_SECONDS, TimeUnit.SECONDS);
   }

   /**
    * Stop refreshing the heartbeat; the runtime worksheet is then recycled as usual.
    */
   public synchronized void stopHeartbeat() {
      if(heartbeat != null) {
         heartbeat.shutdownNow();
         heartbeat = null;
      }
   }

   private void closeWorksheet(String runtimeId) {
      if(runtimeId != null) {
         try {
            worksheetService().closeWorksheet(runtimeId, null);
         }
         catch(Exception e) {
            e.printStackTrace();
         }
      }
   }
   
   public HashMap<String, Object> processCSVUpload(ImportCSVDialogModel importCSVDialogModel, MultipartFile multipartFile, Principal principal) throws Exception {
      ImportCSVDialogController importCSVDialogController = importCSVDialogController();
      CommandDispatcher commandDispatcher = MessageTestUtils.createNoOpCommandDispatcher(principal);
      importCSVDialogController.getUploadFile(multipartFile, runtimeId, principal);
      HashMap<String, Object> result =
         importCSVDialogController.getPreviewTable(importCSVDialogModel, runtimeId, principal);
      importCSVDialogController.setImportCSVDialogModel(importCSVDialogModel, principal, commandDispatcher);
      return result;
   }

   private OpenWorksheetController openWorksheetController() {
      return springBean(OpenWorksheetController.class);
   }

   private RuntimeViewsheetRef runtimeViewsheetRef() {
      return springBean(RuntimeViewsheetRef.class);
   }

   private WorksheetService worksheetService() {
      return springBean(WorksheetService.class);
   }

   private ImportCSVDialogController importCSVDialogController() {
      return springBean(ImportCSVDialogController.class);
   }

   private <T> T springBean(Class<T> type) {
      return ConfigurationContext.getContext().getSpringBean(type);
   }
   
   private static final long HEARTBEAT_SECONDS = 60;
   private final OpenWorksheetEvent openWorksheetEvent;
   private String runtimeId;
   private ScheduledExecutorService heartbeat;
}
