![alpine_header](src/test/resources/img/alpine_header.jpg)

# ch.alpine.tensor

Math Library with exact precision, and physical units
for tensor computations in Java 27.

The tensor library was developed with the following objectives in mind
* support for exact precision using integer fractions
* support for calculation with physical units
* suitable for use in safety-critical real-time systems
* API and string expressions inspired by `Mathematica`

```xml
<dependency>
  <groupId>io.github.datahaki</groupId>
  <artifactId>tensor</artifactId>
  <version>1.1.0</version>
</dependency>
```

Diverse projects rely on the tensor library:

<table>
<tr>
<td>

![usecase_amodeus](src/test/resources/img/usecase_amodeus.png)

Mobility-on-Demand

<td>

![usecase_swisstrolley](src/test/resources/img/usecase_swisstrolley.png)

*SwissTrolley+*

<td>

![usecase_motionplan](src/test/resources/img/usecase_motionplan.png)

Motion Planning

<td>

![usecase_gokart](src/test/resources/img/usecase_gokart.png)

Autonomous Gokart

</tr>
</table>

## ✨ Features

* multi-dimensional arrays: scalars, vectors, matrices, n-linear forms, Lie-algebra ad-tensor, ...
* unstructured, nested tensors, for instance `{{1+2*I[A], -3/4}, {{5.678}, 9[kg*s^-1], 2[m^3]}}`
* scalars are real-, or complex numbers, from finite fields, or quantities with physical units
* values are encoded as exact integer fractions, in double precision, and as `java.math.BigDecimal`
* probability distributions for random variate generation: Binomial-, Poisson-, Exponential-distribution, etc.
* linear solvers `GaussianElimination`, `CholeskyDecomposition`, `QRDecomposition`, `SingularValueDecomposition`
* matrix functions `MatrixExp`, `MatrixLog`, `MatrixSqrt`, ...
* tensor functions `TensorProduct`, `TensorWedge`, `Trace`, `HodgeDual`, ...
* Lie theory: `BakerCampbellHausdorff`
* parametric functions `LinearInterpolation`, `BSplineFunction`
* window functions: Gaussian, Hamming, Hann, Blackman, ...
* spectral analysis: `Fourier`, `SpectrogramArray`
* permutation groups
* elliptic curves
* import from and export to `Mathematica`, `CSV`, and image files

## 📸 Gallery

<table>
<tr>
<td>

![compute_gamma](src/test/resources/img/compute_gamma.png)

Gamma function

<td>

![compute_trigonometry](src/test/resources/img/compute_trigonometry.png)

Trigonometry

<td>

![compute_nylander](src/test/resources/img/compute_nylander.png)

Nylander's formula

<td>

![compute_newton](src/test/resources/img/compute_newton.png)

Newton's method

</tr>
</table>

## 📚 Examples

### 🎯 Exact Precision

Solving systems of linear equations

```java
Tensor matrix = Tensors.matrixInt(new int[][] { { 2, -3, 2 }, { 4, 9, -3 }, { -1, 3, 2 } });
System.out.println(Pretty.of(Inverse.of(matrix)));

[
 [   9/37    4/37   -3/37 ]
 [ -5/111    2/37  14/111 ]
 [   7/37   -1/37   10/37 ]
]
```

Pseudoinverse, Moore-Penrose inverse

```java
Tensor matrix = Tensors.fromString("{{-1 + I, 0}, {-I, 2}, {2 - I, 2 * I}}");
System.out.println(Pretty.of(PseudoInverse.of(matrix)));

[
 [   -1/3-I/3     1/6-I/6     1/6+I/6 ]
 [    1/6-I/3   5/12+I/12  -1/12-I/12 ]
]
```


Nullspace

```java
Tensor matrix = Tensors.fromString("{{-1/3, 0, I}}");
System.out.println(Pretty.of(NullSpace.of(matrix)));

[
 [    1     0  -I/3 ]
 [    0     1     0 ]
]
```

Statistics

```java
Distribution distribution = HypergeometricDistribution.of(10, 50, 100);
System.out.println(RandomVariate.of(distribution, 20));
PDF pdf = PDF.of(distribution);
System.out.println("P(X=3)=" + pdf.at(RealScalar.of(3)));

{6, 5, 1, 4, 3, 4, 7, 5, 7, 4, 6, 3, 5, 4, 5, 4, 6, 2, 6, 7}
P(X=3)=84000/742729
```

### 📐 Physical Quantities

The tensor library implements `Quantity`, i.e. numbers with physical units.
Several algorithms are verified to work with scalars of type `Quantity`.

```java
Tensor matrix = Tensors.fromString( //
  "{{60[m^2], 30[m*rad], 20[kg*m]}, {30[m*rad], 20[rad^2], 15[kg*rad]}, {20[kg*m], 15[kg*rad], 12[kg^2]}}");
CholeskyDecomposition cd = CholeskyDecomposition.of(matrix);
System.out.println(cd.diagonal());
System.out.println(Pretty.of(cd.getL()));
System.out.println(cd.det().divide(Quantity.of(20, "m^2*rad")));

{60[m^2], 5[rad^2], 1/3[kg^2]}
[
 [             1              0              0 ]
 [ 1/2[m^-1*rad]              1              0 ]
 [  1/3[kg*m^-1]   1[kg*rad^-1]              1 ]
]
5[kg^2*rad]
```

The units of a quantity are chosen by the application layer.
For instance, `Quantity.of(3, "Apples")` is valid syntax.

The tensor library contains the resource `/unit/si.properties` that encodes the SI unit system in the familiar strings such as `m`, `kg`, `s`, but the use of this convention is optional.
The example below makes use of these provided definitions

```java
Scalar mass = Quantity.of(300, "g"); // in gram
Scalar a = Quantity.of(981, "cm*s^-2"); // in centi-meters per seconds square
Scalar force = mass.multiply(a);
System.out.println(force);
Scalar force_N = UnitConvert.SI().to(Unit.of("N")).apply(force);
System.out.println(force_N);

294300[cm*g*s^-2]
2943/1000[N]
```

The scalar type `Quantity` was developed in collaboration with *SwissTrolley+*.

### 📅 Date and Time

The tensor library implements `DateTime` for calendar arithmetic and data sets with calendar entries.
The arithmetic and string expressions are identical to those of the java class `LocalDateTime`.

```java
Scalar mean = DateTime.of(2022, Month.FEBRUARY, 28, 12, 00);
Scalar sigma = Quantity.of(30, "h");
Distribution distribution = NormalDistribution.of(mean, sigma);
Scalar guess = RandomVariate.of(distribution);
System.out.println(mean.add(sigma));
System.out.println(guess);

2022-03-01T18:00
2022-03-02T10:12:06.641540174
```

The scalar type `DateTime` was developed in collaboration with *GRZ Technologies*.

### 📦 Miscellaneous

Tensors of rank 3

```java
Tensor ad = LeviCivitaTensor.of(3).negate();
Tensor x = Tensors.vector(7, 2, -4);
Tensor y = Tensors.vector(-3, 5, 2);
System.out.println(ad);
System.out.println(ad.dot(x).dot(y)); // coincides with cross product of x and y

{{{0, 0, 0}, {0, 0, -1}, {0, 1, 0}}, {{0, 0, 1}, {0, 0, 0}, {-1, 0, 0}}, {{0, -1, 0}, {1, 0, 0}, {0, 0, 0}}}
{24, -2, 41}
```

Functions for complex numbers

```java
System.out.println(Sqrt.of(RationalScalar.of(-9, 16)));

3/4*I
```

Several functions support evaluation to higher than machine precision for type `DecimalScalar`.

```java
System.out.println(Exp.of(DecimalScalar.of(10)));
System.out.println(Sqrt.of(DecimalScalar.of(2)));

220255.6579480671651695790064528423`34
1.414213562373095048801688724209698`34
```

The number after the prime indicates the precision of the decimal.
The string representation is compatible with `Mathematica`.

Indices for the `set` and `get` functions start from zero like in C/Java:

```java
Tensor matrix = Array.zeros(3, 4);
matrix.set(Tensors.vector(9, 8, 4, 5), 2);
matrix.set(Tensors.vector(6, 7, 8), Tensor.ALL, 1);
System.out.println(Pretty.of(matrix));
System.out.println(matrix.get(Tensor.ALL, 3)); // extraction of the 4th column

[
 [ 0  6  0  0 ]
 [ 0  7  0  0 ]
 [ 9  8  4  5 ]
]
{0, 0, 5}
```

### 📈 Optimization

Distance-based queries for point sets in Euclidean space

<table>
<tr>
<td>

![ndtree_knearest](src/test/resources/img/ndtree_knearest.png)

k-nearest neighbors

<td>

![ndtree_radius](src/test/resources/img/ndtree_radius.png)

radius search

</tr>
</table>

### 🎨 Visualization

Predefined color gradients

![colordata_gradients](src/test/resources/img/colordata_gradients.png)

Predefined color lists

![colordata_lists](src/test/resources/img/colordata_lists.png)
