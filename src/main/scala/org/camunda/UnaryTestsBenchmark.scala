/*
 * Copyright (c) 2005, 2014, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */


package org.camunda

import org.camunda.UnaryTestsBenchmark.engine
import org.camunda.feel.api.FeelEngineBuilder
import org.openjdk.jmh.annotations._

import java.time.LocalDate
import java.util.concurrent.TimeUnit

/** Parses and evaluates unary-tests in one call, like a DMN engine that evaluates the input entries of
  * a decision table without caching the parsed expressions (e.g. the Camunda 7 DMN engine).
  */
@BenchmarkMode(Array(Mode.Throughput))
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 5, time = 1000, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 10, time = 1000, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
class UnaryTestsBenchmark {

  @Benchmark
  def string(): Any = {
    engine.evaluateUnaryTests(
      expression = """"gold"""",
      inputValue = "silver"
    )
  }

  @Benchmark
  def stringList(): Any = {
    engine.evaluateUnaryTests(
      expression = """"gold","silver","bronze"""",
      inputValue = "platinum"
    )
  }

  @Benchmark
  def negation(): Any = {
    engine.evaluateUnaryTests(
      expression = """not("gold")""",
      inputValue = "silver"
    )
  }

  @Benchmark
  def comparisonNumber(): Any = {
    engine.evaluateUnaryTests(
      expression = ">= 18",
      inputValue = 21
    )
  }

  @Benchmark
  def intervalNumbers(): Any = {
    engine.evaluateUnaryTests(
      expression = "[18..65]",
      inputValue = 21
    )
  }

  @Benchmark
  def comparisonDate(): Any = {
    engine.evaluateUnaryTests(
      expression = """< date("2023-01-01")""",
      inputValue = LocalDate.parse("2026-01-01")
    )
  }

}

object UnaryTestsBenchmark {

  @State(Scope.Benchmark)
  private val engine = FeelEngineBuilder().build()

}
