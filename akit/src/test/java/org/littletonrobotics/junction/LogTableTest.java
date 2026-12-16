// Copyright (c) 2021-2026 Littleton Robotics
// http://github.com/Mechanical-Advantage
//
// Use of this source code is governed by a BSD
// license that can be found in the LICENSE file
// at the root directory of this project.

package org.littletonrobotics.junction;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.wpilib.units.Units.Degrees;
import static org.wpilib.units.Units.FeetPerSecond;
import static org.wpilib.units.Units.InchesPerSecond;
import static org.wpilib.units.Units.Kilograms;
import static org.wpilib.units.Units.MetersPerSecond;
import static org.wpilib.units.Units.Radians;
import static org.wpilib.units.Units.Rotations;
import static org.wpilib.units.Units.Second;

import org.junit.jupiter.api.Test;
import org.wpilib.units.AngleUnit;
import org.wpilib.units.MassUnit;
import org.wpilib.units.Measure;
import org.wpilib.units.VelocityUnit;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.LinearVelocity;
import org.wpilib.units.measure.Velocity;

/*
 * Units tests for testing storing/retrieving entries in a log table.
 */
public class LogTableTest {
  private static record TestRecord(int x, double y) {}

  @Test
  public void TestMeasureExplicit() {
    LogTable table = new LogTable(0);

    // 1. Test putMeasure and getMeasure explicitly
    Angle angle = Rotations.of(0.15);
    table.putMeasure("AngleExplicit", angle);

    Angle defaultAngle = Rotations.of(0.2);
    Angle restoredAngle = table.getMeasure("AngleExplicit", defaultAngle);
    assertTrue(restoredAngle.isEquivalent(angle));

    // Verify stored type and value
    assertEquals(angle.baseUnitMagnitude(), table.get("AngleExplicit").getDouble());
    assertEquals(angle.baseUnit().name(), table.get("AngleExplicit").unitStr);
  }

  @Test
  public void TestMeasureArrayExplicit() {
    LogTable table = new LogTable(0);

    // 1. Test putMeasures and getMeasures explicitly
    Angle[] angles = {Rotations.of(0.15), Degrees.of(45), Radians.of(3.14)};
    table.putMeasures("AnglesExplicit", angles);

    Angle[] emptyArray = {};
    Angle[] restoredAngles = table.getMeasures("AnglesExplicit", emptyArray);

    assertArrayEquals(angles, restoredAngles);

    // Verify stored types and values
    for (int i = 0; i < angles.length; i++) {
      assertEquals(angles[i].baseUnitMagnitude(), table.get("AnglesExplicit").getDoubleArray()[i]);
      assertEquals(angles[i].baseUnit().name(), table.get("AnglesExplicit").unitStr);
    }
  }

  @Test
  public void TestMeasureRecordPassthrough() {
    LogTable table = new LogTable(0);

    // 2. Test put and get delegation on Angle record-measures
    Angle angle = Rotations.of(0.1);
    table.put("AngleRecord", angle); // Calls put(String, R extends Record)

    Angle defaultAngle = Rotations.of(0.2);
    Angle restoredAngle =
        table.get("AngleRecord", defaultAngle); // Calls get(String, R extends Record)
    assertTrue(restoredAngle.isEquivalent(angle));

    // Verify that the delegation redirected it to a measure instead of a struct
    assertEquals(angle.baseUnitMagnitude(), table.get("AngleRecord").getDouble());
    assertEquals(angle.baseUnit().name(), table.get("AngleRecord").unitStr);
    assertTrue(table.get("AngleRecord").customTypeStr == null);
  }

  @Test
  public void TestMeasureArrayRecordPassthrough() {
    LogTable table = new LogTable(0);

    Angle[] angles = {Rotations.of(0.25), Degrees.of(90), Radians.of(6.28)};
    table.put("AnglesRecord", angles);

    Angle[] emptyArray = {};
    Angle[] restoredAngles = table.getMeasures("AnglesRecord", emptyArray);

    assertArrayEquals(angles, restoredAngles);

    // Verify that the delegation redirected it to a measure array instead of a struct array
    for (int i = 0; i < angles.length; i++) {
      assertEquals(angles[i].baseUnitMagnitude(), table.get("AnglesRecord").getDoubleArray()[i]);
      assertEquals(angles[i].baseUnit().name(), table.get("AnglesRecord").unitStr);
    }
  }

  @Test
  public void TestVelocityMeasureArrayRecordPassthrough() {
    LogTable table = new LogTable(0);

    LinearVelocity[] angles = {MetersPerSecond.of(0.25), FeetPerSecond.of(90), InchesPerSecond.of(6.28)};
    table.put("AnglesRecord", angles);

    LinearVelocity[] emptyArray = {};
    LinearVelocity[] restoredAngles = table.getMeasures("AnglesRecord", emptyArray);

    assertArrayEquals(angles, restoredAngles);

    // Verify that the delegation redirected it to a measure array instead of a struct array
    for (int i = 0; i < angles.length; i++) {
      assertEquals(angles[i].baseUnitMagnitude(), table.get("AnglesRecord").getDoubleArray()[i]);
      assertEquals(angles[i].baseUnit().name(), table.get("AnglesRecord").unitStr);
    }
  }

  @Test
  public void TestStandardRecord() {
    LogTable table = new LogTable(0);

    // 3. Test standard records (not measures)
    TestRecord rec = new TestRecord(42, 3.14);
    table.put("NormalRecord", rec);

    TestRecord defaultRec = new TestRecord(0, 0.0);
    TestRecord restoredRec = table.get("NormalRecord", defaultRec);
    assertEquals(rec, restoredRec);

    // Verify that it is stored as a struct
    assertTrue(table.get("NormalRecord").customTypeStr.startsWith("struct:"));
  }

  @Test
  @SuppressWarnings("unchecked")
  public void TestNonRecordMeasureArray() {
    LogTable table = new LogTable(0);

    Measure<AngleUnit>[] measures = new Measure[] { Degrees.of(10), Degrees.of(45) };
    table.putMeasures("NonRecordMeasures", measures);

    Measure<AngleUnit>[] emptyArray = new Measure[] {};
    Measure<AngleUnit>[] restored = table.getMeasures("NonRecordMeasures", emptyArray);

    assertArrayEquals(measures, restored);
  }

  @Test
  @SuppressWarnings("unchecked")
  public void TestCustomUnitMeasureArray() {
    LogTable table = new LogTable(0);

    VelocityUnit<MassUnit> kgPerSecond = Kilograms.per(Second);

    LogTable.registerCustomUnit(kgPerSecond);

    Velocity<MassUnit>[] start = new Velocity[] {
      kgPerSecond.of(10),
      kgPerSecond.of(5)
    };

    table.putMeasures("CustomMeasures", start);

    Velocity<MassUnit>[] empty = new Velocity[] {};
    Velocity<MassUnit>[] roundtrip = table.getMeasures("CustomMeasures", empty);

    assertArrayEquals(start, roundtrip);
  }
}
