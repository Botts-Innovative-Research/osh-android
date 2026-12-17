/***************************** BEGIN LICENSE BLOCK ***************************

 The contents of this file are subject to the Mozilla Public License, v. 2.0.
 If a copy of the MPL was not distributed with this file, You can obtain one
 at http://mozilla.org/MPL/2.0/.

 Software distributed under the License is distributed on an "AS IS" basis,
 WITHOUT WARRANTY OF ANY KIND, either express or implied. See the License
 for the specific language governing rights and limitations under the License.

 The Initial Developer is Botts Innovative Research Inc. Portions created by the Initial
 Developer are Copyright (C) 2025 the Initial Developer. All Rights Reserved.

 ******************************* END LICENSE BLOCK ***************************/

package org.sensorhub.impl.sensor.template;

import android.content.Context;

import org.sensorhub.android.SensorHubService;
import org.sensorhub.api.sensor.SensorException;
import org.sensorhub.impl.sensor.AbstractSensorModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Kalyn Stricklin
 * @since April 6, 2026
 */
public class Sensor extends AbstractSensorModule<TemplateConfig> {
    static final String UID_PREFIX = "urn:osh:sensor:template:";
    static final Logger logger = LoggerFactory.getLogger(Sensor.class.getSimpleName());

    // Android context for system services (BluetoothManager, UsbManager, ...); unused by the template
    private Context context;
    Output output;
    private Thread processingThread;
    private volatile boolean doProcessing;

    @Override
    public void doInit() {
        logger.info("Initializing Sensor");
        // Build.SERIAL is "unknown" on API 29+, so derive the XML ID from ANDROID_ID instead
        this.xmlID = "TEMPLATE_" + TemplateConfig.getUid();
        this.uniqueID = UID_PREFIX + config.getUidWithExt();

        context = SensorHubService.getContext();

        output = new Output(this);
        output.doInit();
        addOutput(output, false);

    }

    @Override
    public void doStart() throws SensorException {
        // Replace this polling loop with the real device connection and acquisition
        doProcessing = true;
        processingThread = new Thread(() -> {
            while (doProcessing) {
                output.setData("Sample Data");
                try {
                    Thread.sleep(config.samplingPeriodMs);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }, "TemplateProcessing");
        processingThread.start();
    }

    @Override
    public void doStop() {
        // Stop everything doStart started, or data keeps flowing after the module stops
        doProcessing = false;
        if (processingThread != null) {
            processingThread.interrupt();
            try {
                processingThread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            processingThread = null;
        }
        logger.info("Sensor stopped");
    }

    @Override
    public boolean isConnected() {
        // A real driver should report the device link state here
        return processingThread != null && processingThread.isAlive();
    }
}
