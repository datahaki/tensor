// code by jph
package ch.alpine.tensor.opt.nd;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.Test;

import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.qty.Quantity;

class NdMapTest {
  @Test
  void test() {
    CoordinateBoundingBox box = CoordinateBounds.of( //
        Tensors.fromString("{-1[m], -2[m], -3[m]}"), //
        Tensors.fromString("{+2[m], +3[m], +4[m]}"));
    NdMap<Integer> ndMap = NdTreeMap.of(box);
    Tensor center = Tensors.fromString("{1[m], 2[m], 3[m]}");
    ndMap.insert(center, 0);
    ndMap.insert(center, 1);
    final NdCenterInterface ndCenterInterface = NdCenters.VECTOR_2_NORM.apply(center);
    {
      Collection<NdMatch<Integer>> collection = NdCollectRadius.of(ndMap, ndCenterInterface, Quantity.of(RealScalar.of(2), "m"));
      assertEquals(collection.size(), 2);
    }
    {
      Collection<NdMatch<Integer>> collection = NdCollectNearest.of(ndMap, ndCenterInterface, 4);
      assertEquals(collection.size(), 2);
    }
    ndMap.insert(center.maps(Scalar::zero), 0);
    ndMap.insert(center, 2);
    ndMap.insert(center.maps(Scalar::zero), 0);
    ndMap.insert(center, 3);
    ndMap.insert(center, 4);
    {
      Collection<NdMatch<Integer>> collection = NdCollectRadius.of(ndMap, ndCenterInterface, Quantity.of(RealScalar.of(2), "m"));
      assertEquals(collection.size(), 5);
    }
    {
      Collection<NdMatch<Integer>> collection = NdCollectNearest.of(ndMap, ndCenterInterface, 4);
      assertEquals(collection.size(), 4);
    }
  }

  @Test
  void testRadius0() {
    CoordinateBoundingBox box = CoordinateBounds.of( //
        Tensors.fromString("{-1[m], -2[m], -3[m]}"), //
        Tensors.fromString("{+2[m], +3[m], +4[m]}"));
    NdMap<Integer> ndMap = NdTreeMap.of(box);
    Tensor center = Tensors.fromString("{1[m], 2[m], 3[m]}");
    ndMap.insert(center, 0);
    ndMap.insert(center, 1);
    ndMap.insert(center.maps(Scalar::zero), 0);
    final NdCenterInterface ndCenterInterface = NdCenters.VECTOR_2_NORM.apply(center);
    {
      Collection<NdMatch<Integer>> collection = NdCollectRadius.of(ndMap, ndCenterInterface, Quantity.of(RealScalar.of(0), "m"));
      assertEquals(collection.size(), 2);
    }
    {
      Collection<NdMatch<Integer>> collection = NdCollectNearest.of(ndMap, ndCenterInterface, 4);
      assertEquals(collection.size(), 3);
    }
    ndMap.insert(center, 2);
    ndMap.insert(center.maps(Scalar::zero), 0);
    ndMap.insert(center, 3);
    ndMap.insert(center, 4);
    {
      Collection<NdMatch<Integer>> collection = NdCollectRadius.of(ndMap, ndCenterInterface, Quantity.of(RealScalar.of(0), "m"));
      assertEquals(collection.size(), 5);
      // IO.println(collection);
      List<Integer> list = collection.stream().map(ndm -> ndm.value()).sorted().toList();
      assertEquals(list, List.of(0, 1, 2, 3, 4));
    }
    {
      Collection<NdMatch<Integer>> collection = NdCollectNearest.of(ndMap, ndCenterInterface, 4);
      assertEquals(collection.size(), 4);
    }
  }
}
