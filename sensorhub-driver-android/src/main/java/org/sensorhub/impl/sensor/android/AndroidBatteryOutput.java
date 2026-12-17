/***************************** BEGIN LICENSE BLOCK ***************************

The contents of this file are subject to the Mozilla Public License, v. 2.0.
If a copy of the MPL was not distributed with this file, You can obtain one
at http://mozilla.org/MPL/2.0/.

Software distributed under the License is distributed on an "AS IS" basis,
WITHOUT WARRANTY OF ANY KIND, either express or implied. See the License
for the specific language governing rights and limitations under the License.

Copyright (C) 2026 GeoRobotiX Innovative Research LLC. All Rights Reserved.

******************************* END LICENSE BLOCK ***************************/

package org.sensorhub.impl.sensor.android;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Handler;

import net.opengis.swe.v20.DataBlock;
import net.opengis.swe.v20.DataComponent;
import net.opengis.swe.v20.DataEncoding;

import org.sensorhub.android.SensorHubService;
import org.sensorhub.api.data.DataEvent;
import org.sensorhub.api.sensor.SensorException;
import org.sensorhub.impl.sensor.AbstractSensorOutput;
import org.vast.swe.SWEHelper;


/**
 * <p>
 * Implementation of data interface for Android battery status
 * </p>
 */
public class AndroidBatteryOutput extends AbstractSensorOutput<AndroidSensorsDriver> implements IAndroidOutput
{
    private static final String NAME = "battery_data";

    DataComponent dataStruct;
    DataEncoding dataEncoding;
    BroadcastReceiver batteryReceiver;


    protected AndroidBatteryOutput(AndroidSensorsDriver parentModule)
    {
        super(NAME, parentModule);

        SWEHelper fac = new SWEHelper();
        dataStruct = fac.createRecord()
            .name(NAME)
            .label("Battery Status")
            .definition(SWEHelper.getPropertyUri("BatteryStatus"))
            .addField("time", fac.createTime()
                .asSamplingTimeIsoUTC())
            .addField("level", fac.createQuantity()
                .label("Battery Level")
                .description("Battery charge level")
                .definition(SWEHelper.getPropertyUri("BatteryLevel"))
                .uom("%"))
            .addField("charging", fac.createCategory()
                .label("Charging State")
                .description("Battery charging status")
                .definition(SWEHelper.getPropertyUri("ChargingState"))
                .addAllowedValues("Unknown", "Not Charging", "Charging", "Full"))
            .addField("temperature", fac.createQuantity()
                .label("Battery Temperature")
                .description("Battery temperature")
                .definition(SWEHelper.getPropertyUri("Temperature"))
                .uom("Cel"))
            .build();

        dataEncoding = fac.newTextEncoding(",", "\n");
    }


    @Override
    public String getName()
    {
        return NAME;
    }

    @Override
    public void start(Handler eventHandler) throws SensorException
    {
        Context ctx = SensorHubService.getContext();

        batteryReceiver = new BroadcastReceiver()
        {
            @Override
            public void onReceive(Context context, Intent intent)
            {
                int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
                int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                int tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);

                double pct = (scale > 0) ? (level * 100.0 / scale) : -1;
                String charging;
                switch (status)
                {
                    case BatteryManager.BATTERY_STATUS_CHARGING:
                        charging = "Charging";
                        break;
                    case BatteryManager.BATTERY_STATUS_FULL:
                        charging = "Full";
                        break;
                    case BatteryManager.BATTERY_STATUS_NOT_CHARGING:
                    case BatteryManager.BATTERY_STATUS_DISCHARGING:
                        charging = "Not Charging";
                        break;
                    default:
                        charging = "Unknown";
                }
                double tempC = tempTenths / 10.0;

                setData(pct, charging, tempC);
            }
        };

        ctx.registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED), null, eventHandler);
    }


    public void setData(Double pct, String charging, Double tempC) {
        DataBlock dataBlock;
        if (latestRecord == null)
            dataBlock = dataStruct.createDataBlock();
        else
            dataBlock = latestRecord.renew();
        dataBlock.setDoubleValue(0, System.currentTimeMillis() / 1000.0);
        dataBlock.setDoubleValue(1, pct);
        dataBlock.setStringValue(2, charging);
        dataBlock.setDoubleValue(3, tempC);

        latestRecord = dataBlock;
        latestRecordTime = System.currentTimeMillis();
        eventHandler.publish(new DataEvent(latestRecordTime, AndroidBatteryOutput.this, dataBlock));
    }


    @Override
    public void stop()
    {
        if (batteryReceiver != null)
        {
            try { SensorHubService.getContext().unregisterReceiver(batteryReceiver); }
            catch (IllegalArgumentException ignored) {}
            batteryReceiver = null;
        }
    }


    @Override
    public double getAverageSamplingPeriod()
    {
        return 60.0; // battery changes are infrequent
    }


    @Override
    public DataComponent getRecordDescription()
    {
        return dataStruct;
    }


    @Override
    public DataEncoding getRecommendedEncoding()
    {
        return dataEncoding;
    }
}
